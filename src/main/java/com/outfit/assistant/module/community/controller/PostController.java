package com.outfit.assistant.module.community.controller;

import com.outfit.assistant.common.result.Result;
import com.outfit.assistant.module.community.dto.request.CommentRequest;
import com.outfit.assistant.module.community.dto.request.CreatePostRequest;
import com.outfit.assistant.module.community.dto.response.CommentVO;
import com.outfit.assistant.module.community.dto.response.PostVO;
import com.outfit.assistant.module.community.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "穿搭社区")
@RestController
@RequestMapping("/community")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    // ===== 帖子 =====

    @Operation(summary = "发布帖子")
    @PostMapping("/post/{userId}")
    public Result<PostVO> createPost(@PathVariable Long userId, @Valid @RequestBody CreatePostRequest request) {
        return Result.success(postService.createPost(userId, request));
    }

    @Operation(summary = "帖子详情")
    @GetMapping("/post/{postId}")
    public Result<PostVO> getPostDetail(@PathVariable Long postId, @RequestParam Long userId) {
        return Result.success(postService.getPostDetail(postId, userId));
    }

    @Operation(summary = "帖子列表")
    @GetMapping("/posts")
    public Result<List<PostVO>> listPosts(
            @RequestParam(required = false) String tag,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam Long userId) {
        return Result.success(postService.listPosts(tag, userId, page, pageSize));
    }

    @Operation(summary = "我的帖子")
    @GetMapping("/my/{userId}")
    public Result<List<PostVO>> myPosts(@PathVariable Long userId,
                                         @RequestParam(defaultValue = "1") int page,
                                         @RequestParam(defaultValue = "20") int pageSize) {
        return Result.success(postService.myPosts(userId, page, pageSize));
    }

    @Operation(summary = "删除帖子")
    @DeleteMapping("/post/{postId}")
    public Result<Void> deletePost(@RequestParam Long userId, @PathVariable Long postId) {
        postService.deletePost(userId, postId);
        return Result.success();
    }

    // ===== 推流 =====

    @Operation(summary = "推荐流（按热度排序）")
    @GetMapping("/feed")
    public Result<List<PostVO>> feed(@RequestParam Long userId,
                                      @RequestParam(defaultValue = "1") int page,
                                      @RequestParam(defaultValue = "20") int pageSize) {
        return Result.success(postService.feed(userId, page, pageSize));
    }

    // ===== 点赞 =====

    @Operation(summary = "点赞/取消点赞")
    @PostMapping("/post/{postId}/like")
    public Result<Map<String, Object>> toggleLike(@RequestParam Long userId, @PathVariable Long postId) {
        boolean liked = postService.toggleLike(userId, postId);
        return Result.success(Map.of("liked", liked));
    }

    // ===== 评论 =====

    @Operation(summary = "获取评论列表")
    @GetMapping("/post/{postId}/comments")
    public Result<List<CommentVO>> getComments(@PathVariable Long postId, @RequestParam Long userId) {
        return Result.success(postService.getComments(postId, userId));
    }

    @Operation(summary = "添加评论")
    @PostMapping("/post/{postId}/comment")
    public Result<CommentVO> addComment(@RequestParam Long userId, @PathVariable Long postId,
                                         @Valid @RequestBody CommentRequest request) {
        return Result.success(postService.addComment(userId, postId, request));
    }

    @Operation(summary = "删除评论")
    @DeleteMapping("/comment/{commentId}")
    public Result<Void> deleteComment(@RequestParam Long userId, @PathVariable Long commentId) {
        postService.deleteComment(userId, commentId);
        return Result.success();
    }

    // ===== 收藏 =====

    @Operation(summary = "收藏/取消收藏")
    @PostMapping("/post/{postId}/favorite")
    public Result<Map<String, Object>> toggleFavorite(@RequestParam Long userId, @PathVariable Long postId) {
        boolean favorited = postService.toggleFavorite(userId, postId);
        return Result.success(Map.of("favorited", favorited));
    }

    @Operation(summary = "我的收藏")
    @GetMapping("/my/favorites/{userId}")
    public Result<List<PostVO>> myFavorites(@PathVariable Long userId,
                                             @RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "20") int pageSize) {
        return Result.success(postService.myFavorites(userId, page, pageSize));
    }

    // ===== 标签 =====

    @Operation(summary = "获取热门标签")
    @GetMapping("/tags")
    public Result<List<String>> getHotTags() {
        return Result.success(postService.getHotTags());
    }
}
