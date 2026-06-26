package com.outfit.assistant.module.community.service;

import com.outfit.assistant.module.community.dto.request.CommentRequest;
import com.outfit.assistant.module.community.dto.request.CreatePostRequest;
import com.outfit.assistant.module.community.dto.response.CommentVO;
import com.outfit.assistant.module.community.dto.response.PostVO;

import java.util.List;

public interface PostService {

    // ===== 帖子 =====
    PostVO createPost(Long userId, CreatePostRequest request);
    PostVO getPostDetail(Long postId, Long currentUserId);
    List<PostVO> listPosts(String tag, Long currentUserId, int page, int pageSize);
    List<PostVO> myPosts(Long userId, int page, int pageSize);
    void deletePost(Long userId, Long postId);

    // ===== 推流（按热度推荐） =====
    List<PostVO> feed(Long currentUserId, int page, int pageSize);

    // ===== 点赞 =====
    boolean toggleLike(Long userId, Long postId);

    // ===== 评论 =====
    List<CommentVO> getComments(Long postId, Long currentUserId);
    CommentVO addComment(Long userId, Long postId, CommentRequest request);
    void deleteComment(Long userId, Long commentId);

    // ===== 收藏 =====
    boolean toggleFavorite(Long userId, Long postId);
    List<PostVO> myFavorites(Long userId, int page, int pageSize);

    // ===== 标签 =====
    List<String> getHotTags();
}
