package com.outfit.assistant.module.community.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.outfit.assistant.common.exception.BusinessException;
import com.outfit.assistant.module.community.dto.request.CommentRequest;
import com.outfit.assistant.module.community.dto.request.CreatePostRequest;
import com.outfit.assistant.module.community.dto.response.CommentVO;
import com.outfit.assistant.module.community.dto.response.PostVO;
import com.outfit.assistant.module.community.entity.Post;
import com.outfit.assistant.module.community.entity.PostComment;
import com.outfit.assistant.module.community.entity.PostFavorite;
import com.outfit.assistant.module.community.entity.PostLike;
import com.outfit.assistant.module.community.mapper.PostCommentMapper;
import com.outfit.assistant.module.community.mapper.PostFavoriteMapper;
import com.outfit.assistant.module.community.mapper.PostLikeMapper;
import com.outfit.assistant.module.community.mapper.PostMapper;
import com.outfit.assistant.module.community.service.PostService;
import com.outfit.assistant.module.memory.service.UserMemoryService;
import com.outfit.assistant.module.user.entity.User;
import com.outfit.assistant.module.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private static final List<String> HOT_TAGS = List.of(
            "职场", "校园", "约会", "运动", "旅行", "派对",
            "通勤", "休闲", "商务", "复古", "极简", "甜美",
            "街头", "度假", "正式", "居家", "婚礼", "面试"
    );

    private final PostMapper postMapper;
    private final PostLikeMapper likeMapper;
    private final PostCommentMapper commentMapper;
    private final PostFavoriteMapper favoriteMapper;
    private final UserMapper userMapper;
    private final UserMemoryService userMemoryService;

    // ==================== 帖子 ====================

    @Override
    @Transactional
    public PostVO createPost(Long userId, CreatePostRequest request) {
        Post post = new Post();
        post.setUserId(userId);
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setImages(request.getImages() != null ? JSON.toJSONString(request.getImages()) : null);
        post.setTags(request.getTags() != null ? String.join(",", request.getTags()) : null);
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setFavoriteCount(0);
        post.setStatus(1);
        postMapper.insert(post);

        // 记忆：记录发布行为
        List<String> tagList = request.getTags();
        if (tagList != null && !tagList.isEmpty()) {
            userMemoryService.recordBehavior(userId, "create_post", "post", post.getId(), tagList);
        }

        return toPostVO(post, userId, false, false);
    }

    @Override
    public PostVO getPostDetail(Long postId, Long currentUserId) {
        Post post = postMapper.selectById(postId);
        if (post == null || post.getDeleted() == 1) {
            throw new BusinessException(404, "帖子不存在");
        }
        // 增加浏览量
        post.setViewCount(post.getViewCount() + 1);
        postMapper.updateById(post);

        boolean liked = likeMapper.selectCount(
                new LambdaQueryWrapper<PostLike>().eq(PostLike::getUserId, currentUserId).eq(PostLike::getPostId, postId)) > 0;
        boolean favorited = favoriteMapper.selectCount(
                new LambdaQueryWrapper<PostFavorite>().eq(PostFavorite::getUserId, currentUserId).eq(PostFavorite::getPostId, postId)) > 0;

        // 记忆：记录浏览行为
        List<String> tags = parseTags(post.getTags());
        if (!tags.isEmpty()) {
            userMemoryService.recordBehavior(currentUserId, "browse", "post", postId, tags);
        }

        return toPostVO(post, currentUserId, liked, favorited);
    }

    @Override
    public List<PostVO> listPosts(String tag, Long currentUserId, int page, int pageSize) {
        Page<Post> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<Post>()
                .eq(Post::getStatus, 1)
                .orderByDesc(Post::getCreatedAt);
        if (StrUtil.isNotBlank(tag)) {
            wrapper.like(Post::getTags, tag);
        }
        List<Post> posts = postMapper.selectPage(pageParam, wrapper).getRecords();
        return attachUserInteraction(posts, currentUserId);
    }

    @Override
    public List<PostVO> myPosts(Long userId, int page, int pageSize) {
        Page<Post> pageParam = new Page<>(page, pageSize);
        List<Post> posts = postMapper.selectPage(pageParam,
                new LambdaQueryWrapper<Post>().eq(Post::getUserId, userId).orderByDesc(Post::getCreatedAt)).getRecords();
        return attachUserInteraction(posts, userId);
    }

    @Override
    @Transactional
    public void deletePost(Long userId, Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null) throw new BusinessException(404, "帖子不存在");
        if (!post.getUserId().equals(userId)) throw new BusinessException(403, "只能删除自己的帖子");
        postMapper.deleteById(postId);
    }

    // ==================== 推流 ====================

    @Override
    public List<PostVO> feed(Long currentUserId, int page, int pageSize) {
        // 按热度排序：点赞+评论+收藏 综合排序，时间衰减
        Page<Post> pageParam = new Page<>(page, pageSize);
        List<Post> posts = postMapper.selectPage(pageParam,
                new LambdaQueryWrapper<Post>()
                        .eq(Post::getStatus, 1)
                        .orderByDesc(Post::getLikeCount)
                        .orderByDesc(Post::getCommentCount)
                        .orderByDesc(Post::getCreatedAt)).getRecords();
        return attachUserInteraction(posts, currentUserId);
    }

    // ==================== 点赞 ====================

    @Override
    @Transactional
    public boolean toggleLike(Long userId, Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null) throw new BusinessException(404, "帖子不存在");

        PostLike exist = likeMapper.selectOne(
                new LambdaQueryWrapper<PostLike>().eq(PostLike::getUserId, userId).eq(PostLike::getPostId, postId));
        if (exist != null) {
            likeMapper.deleteById(exist.getId());
            if (post.getLikeCount() > 0) post.setLikeCount(post.getLikeCount() - 1);
            postMapper.updateById(post);
            // 记忆：取消点赞 → 减少偏好权重
            return false;
        } else {
            PostLike like = new PostLike();
            like.setUserId(userId);
            like.setPostId(postId);
            likeMapper.insert(like);
            post.setLikeCount(post.getLikeCount() + 1);
            postMapper.updateById(post);

            // 记忆：记录点赞行为
            List<String> tags = parseTags(post.getTags());
            if (!tags.isEmpty()) {
                userMemoryService.recordBehavior(userId, "like", "post", postId, tags);
            }
            return true;
        }
    }

    // ==================== 评论 ====================

    @Override
    public List<CommentVO> getComments(Long postId, Long currentUserId) {
        List<PostComment> comments = commentMapper.selectList(
                new LambdaQueryWrapper<PostComment>()
                        .eq(PostComment::getPostId, postId)
                        .orderByAsc(PostComment::getCreatedAt));

        Map<Long, String> userNames = getUserNames(comments.stream().map(PostComment::getUserId).toList());
        Map<Long, String> replyNames = new HashMap<>();
        List<Long> parentIds = comments.stream().map(PostComment::getParentId).filter(Objects::nonNull).toList();
        if (!parentIds.isEmpty()) {
            commentMapper.selectBatchIds(parentIds).forEach(
                    c -> replyNames.put(c.getId(), userNames.getOrDefault(c.getUserId(), "未知")));
        }

        return comments.stream().map(c -> CommentVO.builder()
                .id(c.getId())
                .userId(c.getUserId())
                .userName(userNames.getOrDefault(c.getUserId(), "未知"))
                .content(c.getContent())
                .parentId(c.getParentId())
                .replyToName(c.getParentId() != null ? replyNames.get(c.getParentId()) : null)
                .createdAt(c.getCreatedAt())
                .build()).toList();
    }

    @Override
    @Transactional
    public CommentVO addComment(Long userId, Long postId, CommentRequest request) {
        Post post = postMapper.selectById(postId);
        if (post == null) throw new BusinessException(404, "帖子不存在");

        PostComment comment = new PostComment();
        comment.setUserId(userId);
        comment.setPostId(postId);
        comment.setContent(request.getContent());
        comment.setParentId(request.getParentId());
        commentMapper.insert(comment);

        post.setCommentCount(post.getCommentCount() + 1);
        postMapper.updateById(post);

        // 记忆：记录评论行为
        List<String> tags = parseTags(post.getTags());
        if (!tags.isEmpty()) {
            userMemoryService.recordBehavior(userId, "comment", "post", postId, tags);
        }

        User user = userMapper.selectById(userId);
        return CommentVO.builder()
                .id(comment.getId())
                .userId(userId)
                .userName(user != null ? user.getNickname() : "未知")
                .content(comment.getContent())
                .parentId(comment.getParentId())
                .createdAt(comment.getCreatedAt())
                .build();
    }

    @Override
    @Transactional
    public void deleteComment(Long userId, Long commentId) {
        PostComment comment = commentMapper.selectById(commentId);
        if (comment == null) throw new BusinessException(404, "评论不存在");
        if (!comment.getUserId().equals(userId)) throw new BusinessException(403, "只能删除自己的评论");
        commentMapper.deleteById(commentId);
    }

    // ==================== 收藏 ====================

    @Override
    @Transactional
    public boolean toggleFavorite(Long userId, Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null) throw new BusinessException(404, "帖子不存在");

        PostFavorite exist = favoriteMapper.selectOne(
                new LambdaQueryWrapper<PostFavorite>().eq(PostFavorite::getUserId, userId).eq(PostFavorite::getPostId, postId));
        if (exist != null) {
            favoriteMapper.deleteById(exist.getId());
            if (post.getFavoriteCount() > 0) post.setFavoriteCount(post.getFavoriteCount() - 1);
            postMapper.updateById(post);
            return false;
        } else {
            PostFavorite fav = new PostFavorite();
            fav.setUserId(userId);
            fav.setPostId(postId);
            favoriteMapper.insert(fav);
            post.setFavoriteCount(post.getFavoriteCount() + 1);
            postMapper.updateById(post);

            // 记忆：记录收藏行为
            List<String> tags = parseTags(post.getTags());
            if (!tags.isEmpty()) {
                userMemoryService.recordBehavior(userId, "favorite", "post", postId, tags);
            }
            return true;
        }
    }

    @Override
    public List<PostVO> myFavorites(Long userId, int page, int pageSize) {
        Page<PostFavorite> favPage = new Page<>(page, pageSize);
        List<PostFavorite> favs = favoriteMapper.selectPage(favPage,
                new LambdaQueryWrapper<PostFavorite>().eq(PostFavorite::getUserId, userId).orderByDesc(PostFavorite::getCreatedAt)).getRecords();
        if (favs.isEmpty()) return List.of();

        Set<Long> postIds = favs.stream().map(PostFavorite::getPostId).collect(Collectors.toSet());
        List<Post> posts = postMapper.selectBatchIds(postIds);
        return attachUserInteraction(posts, userId);
    }

    // ==================== 标签 ====================

    @Override
    public List<String> getHotTags() {
        return HOT_TAGS;
    }

    // ==================== 内部方法 ====================

    private List<PostVO> attachUserInteraction(List<Post> posts, Long currentUserId) {
        if (posts.isEmpty()) return List.of();

        Set<Long> postIds = posts.stream().map(Post::getId).collect(Collectors.toSet());

        // 批量查询点赞和收藏状态
        Set<Long> likedPostIds = likeMapper.selectList(
                new LambdaQueryWrapper<PostLike>().eq(PostLike::getUserId, currentUserId).in(PostLike::getPostId, postIds))
                .stream().map(PostLike::getPostId).collect(Collectors.toSet());
        Set<Long> favPostIds = favoriteMapper.selectList(
                new LambdaQueryWrapper<PostFavorite>().eq(PostFavorite::getUserId, currentUserId).in(PostFavorite::getPostId, postIds))
                .stream().map(PostFavorite::getPostId).collect(Collectors.toSet());

        return posts.stream().map(p -> toPostVO(p, currentUserId,
                likedPostIds.contains(p.getId()), favPostIds.contains(p.getId()))).toList();
    }

    private PostVO toPostVO(Post post, Long currentUserId, boolean liked, boolean favorited) {
        User author = userMapper.selectById(post.getUserId());
        return PostVO.builder()
                .id(post.getId())
                .userId(post.getUserId())
                .authorName(author != null ? author.getNickname() : "未知")
                .authorAvatar(author != null ? author.getAvatarUrl() : null)
                .title(post.getTitle())
                .content(post.getContent())
                .images(post.getImages() != null ? JSON.parseArray(post.getImages(), String.class) : null)
                .tags(post.getTags() != null ? Arrays.asList(post.getTags().split(",")) : null)
                .viewCount(post.getViewCount())
                .likeCount(post.getLikeCount())
                .commentCount(post.getCommentCount())
                .favoriteCount(post.getFavoriteCount())
                .liked(liked)
                .favorited(favorited)
                .createdAt(post.getCreatedAt())
                .build();
    }

    private List<String> parseTags(String tagsStr) {
        if (StrUtil.isBlank(tagsStr)) return List.of();
        return Arrays.stream(tagsStr.split(","))
                .map(String::trim)
                .filter(StrUtil::isNotBlank)
                .toList();
    }

    private Map<Long, String> getUserNames(List<Long> userIds) {
        if (userIds.isEmpty()) return Map.of();
        return userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, User::getNickname, (a, b) -> a));
    }
}
