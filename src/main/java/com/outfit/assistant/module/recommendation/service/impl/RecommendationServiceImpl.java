package com.outfit.assistant.module.recommendation.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.outfit.assistant.agent.llm.LLMService;
import com.outfit.assistant.agent.llm.LLMServiceFactory;
import com.outfit.assistant.agent.prompt.PromptTemplate;
import com.outfit.assistant.module.body.entity.BodyProfile;
import com.outfit.assistant.module.body.entity.UserPreference;
import com.outfit.assistant.module.body.mapper.BodyProfileMapper;
import com.outfit.assistant.module.body.mapper.UserPreferenceMapper;
import com.outfit.assistant.module.recommendation.dto.request.FeedbackRequest;
import com.outfit.assistant.module.recommendation.dto.request.RecommendationRequest;
import com.outfit.assistant.module.recommendation.dto.response.OutfitVO;
import com.outfit.assistant.module.recommendation.dto.response.RecommendationResponse;
import com.outfit.assistant.module.recommendation.engine.HybridEngine;
import com.outfit.assistant.module.recommendation.engine.rule.RuleContext;
import com.outfit.assistant.module.recommendation.entity.RecommendationRecord;
import com.outfit.assistant.module.recommendation.mapper.RecommendationMapper;
import com.outfit.assistant.module.recommendation.service.RecommendationService;
import com.outfit.assistant.module.wardrobe.entity.ClothingItem;
import com.outfit.assistant.module.wardrobe.mapper.ClothingItemMapper;
import com.outfit.assistant.module.weather.dto.WeatherVO;
import com.outfit.assistant.module.weather.service.WeatherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendationServiceImpl implements RecommendationService {

    private final HybridEngine hybridEngine;
    private final WeatherService weatherService;
    private final ClothingItemMapper clothingItemMapper;
    private final BodyProfileMapper bodyProfileMapper;
    private final UserPreferenceMapper preferenceMapper;
    private final RecommendationMapper recommendationMapper;
    private final LLMServiceFactory llmServiceFactory;
    private final PromptTemplate promptTemplate;

    @Override
    public RecommendationResponse getRecommendation(Long userId, RecommendationRequest request) {
        // 1. 获取天气
        WeatherVO weather = fetchWeather(request);

        // 2. 获取用户数据
        List<ClothingItem> wardrobe = getUserWardrobe(userId);
        BodyProfile bodyProfile = bodyProfileMapper.selectOne(
                new LambdaQueryWrapper<BodyProfile>()
                        .eq(BodyProfile::getUserId, userId)
                        .orderByDesc(BodyProfile::getMeasureDate)
                        .last("LIMIT 1"));
        UserPreference preference = preferenceMapper.selectOne(
                new LambdaQueryWrapper<UserPreference>()
                        .eq(UserPreference::getUserId, userId));

        if (wardrobe.isEmpty()) {
            return recommendWithoutWardrobe(userId, request, weather, bodyProfile, preference);
        }

        // 3. 构建规则引擎上下文
        RuleContext context = RuleContext.builder()
                .userId(userId)
                .occasion(request.getOccasion())
                .mood(request.getMood())
                .temperature(weather != null ? weather.getTemp() : request.getTemperature())
                .weatherCondition(weather != null ? weather.getConditionDesc() : null)
                .wardrobeItems(wardrobe)
                .bodyProfile(bodyProfile)
                .preference(preference)
                .build();

        // 4. 执行混合推荐
        HybridEngine.EngineResult engineResult = hybridEngine.recommend(context);

        // 5. 构建推荐方案（基于规则结果 + LLM）
        RecommendationResponse response = buildRecommendation(engineResult, weather);

        // 6. 保存推荐记录
        saveRecommendationRecord(userId, request, response);

        return response;
    }

    @Override
    public RecommendationResponse getRuleBasedRecommendation(Long userId, RecommendationRequest request) {
        // 降级：纯规则推荐，不依赖LLM
        WeatherVO weather = fetchWeather(request);
        List<ClothingItem> wardrobe = getUserWardrobe(userId);

        if (wardrobe.isEmpty()) {
            return recommendWithoutWardrobe(userId, request, weather, null, null);
        }

        RuleContext context = RuleContext.builder()
                .userId(userId)
                .occasion(request.getOccasion())
                .temperature(weather != null ? weather.getTemp() : request.getTemperature())
                .weatherCondition(weather != null ? weather.getConditionDesc() : null)
                .wardrobeItems(wardrobe)
                .build();

        HybridEngine.EngineResult engineResult = hybridEngine.recommend(context);

        // 简单构建规则推荐
        List<OutfitVO> outfits = new ArrayList<>();
        if (!wardrobe.isEmpty()) {
            // 取前几个衣物作为demo推荐
            List<ClothingItem> topItems = wardrobe.stream().limit(3).toList();
            List<OutfitVO.OutfitItemVO> items = topItems.stream()
                    .map(item -> OutfitVO.OutfitItemVO.builder()
                            .clothingId(item.getId())
                            .name(item.getName())
                            .colorName(item.getColorName())
                            .imageUrl(item.getImageUrl())
                            .build())
                    .toList();

            outfits.add(OutfitVO.builder()
                    .name("今日推荐搭配")
                    .description(engineResult.getReasons())
                    .items(items)
                    .build());
        }

        return RecommendationResponse.builder()
                .title("穿搭推荐（规则模式）")
                .explanation(engineResult.getReasons())
                .outfits(outfits)
                .mode("rule")
                .build();
    }

    @Override
    @Transactional
    public void submitFeedback(FeedbackRequest request) {
        RecommendationRecord record = recommendationMapper.selectById(request.getRecordId());
        if (record != null) {
            record.setFeedback(request.getFeedback());
            recommendationMapper.updateById(record);
            log.info("用户反馈已记录: recordId={}, feedback={}", request.getRecordId(), request.getFeedback());
        }
    }

    private WeatherVO fetchWeather(RecommendationRequest request) {
        if (request.getTemperature() != null) {
            return WeatherVO.builder().temp(request.getTemperature()).build();
        }
        if (StrUtil.isNotBlank(request.getCityId())) {
            return weatherService.getWeatherByCityId(request.getCityId());
        }
        if (StrUtil.isNotBlank(request.getCityName())) {
            return weatherService.getWeatherByCityName(request.getCityName());
        }
        return null;
    }

    private List<ClothingItem> getUserWardrobe(Long userId) {
        return clothingItemMapper.selectList(
                new LambdaQueryWrapper<ClothingItem>()
                        .eq(ClothingItem::getUserId, userId)
                        .eq(ClothingItem::getStatus, 0));
    }

    private RecommendationResponse buildRecommendation(HybridEngine.EngineResult engineResult, WeatherVO weather) {
        String weatherSummary = weather != null
                ? String.format("%d℃ %s", weather.getTemp(), weather.getConditionDesc())
                : "天气信息未知";

        // 从衣柜中选择合适的衣物组合
        List<ClothingItem> available = engineResult.getContext().getWardrobeItems();

        // 构建多套穿搭方案
        List<OutfitVO> outfits = generateOutfitOptions(available, engineResult);

        return RecommendationResponse.builder()
                .title("今日穿搭推荐")
                .explanation(engineResult.getReasons())
                .outfits(outfits)
                .mode("hybrid")
                .followUpQuestion("你觉得这套搭配怎么样？需要调整风格或者换一件单品吗？")
                .weatherSummary(weatherSummary)
                .build();
    }

    private List<OutfitVO> generateOutfitOptions(List<ClothingItem> items, HybridEngine.EngineResult engineResult) {
        // 按分类分组
        var byCategory = items.stream()
                .collect(Collectors.groupingBy(ClothingItem::getCategoryId));

        List<OutfitVO> outfits = new ArrayList<>();

        // 方案1：主要搭配
        outfits.add(buildOutfit("今日主推", "最适合今日场合的搭配", items, byCategory, engineResult));

        // 方案2：备选
        if (items.size() > 3) {
            outfits.add(buildOutfit("备选方案", "另一种风格的搭配", items, byCategory, engineResult));
        }

        return outfits;
    }

    private OutfitVO buildOutfit(String name, String desc, List<ClothingItem> items,
                                  java.util.Map<Integer, List<ClothingItem>> byCategory,
                                  HybridEngine.EngineResult engineResult) {
        List<OutfitVO.OutfitItemVO> outfitItems = new ArrayList<>();

        // 尝试从不同分类中各取一件
        // 上装、下装、外套、鞋
        for (var entry : byCategory.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                ClothingItem item = entry.getValue().get(0);
                outfitItems.add(OutfitVO.OutfitItemVO.builder()
                        .clothingId(item.getId())
                        .name(item.getName())
                        .categoryName(null) // 会在VO层补齐
                        .colorName(item.getColorName())
                        .color(item.getColor())
                        .imageUrl(item.getImageUrl())
                        .brand(item.getBrand())
                        .build());
            }
        }

        return OutfitVO.builder()
                .name(name)
                .description(desc)
                .items(outfitItems)
                .occasionNote("适合" + engineResult.getContext().getOccasion())
                .build();
    }

    /**
     * 衣柜为空时的文字版穿搭建议（降级策略）
     * 调用LLM生成通用穿搭指南，不依赖用户衣柜
     */
    private RecommendationResponse recommendWithoutWardrobe(
            Long userId, RecommendationRequest request,
            WeatherVO weather, BodyProfile bodyProfile, UserPreference preference) {

        String weatherSummary = weather != null
                ? String.format("%d℃ %s", weather.getTemp(), weather.getConditionDesc())
                : "未知";
        String occasion = request.getOccasion() != null ? request.getOccasion() : "日常";
        String mood = request.getMood() != null ? request.getMood() : "";

        // 构建LLM请求上下文
        StringBuilder userContext = new StringBuilder();
        if (bodyProfile != null) {
            userContext.append(String.format("- 体型：%s，身高：%scm，体重：%skg\n",
                    bodyProfile.getBodyShape(), bodyProfile.getHeight(), bodyProfile.getWeight()));
        }
        if (preference != null) {
            userContext.append(String.format("- 风格偏好：%s\n- 颜色偏好：%s\n",
                    preference.getStylePreferences(), preference.getColorPreferences()));
        }

        // 调用LLM生成文字版建议
        LLMService llm = llmServiceFactory.getService();
        String systemPrompt = promptTemplate.recommendationSystemPrompt();
        String userPrompt = String.format("""
                用户目前还没有添加衣物到衣柜，无法进行具体的单品推荐。
                请根据以下信息，给出通用的穿搭建议（文字版，不需要具体衣物）：

                场合：%s
                天气：%s
                心情：%s
                用户信息：
                %s

                要求：
                1. 给出该场合下通用的穿搭公式和配色建议
                2. 建议用户去购买/添加哪些类型的单品
                3. 保持专业温柔的语气
                """, occasion, weatherSummary, mood, userContext);

        String llmSuggestion = llm.chat(systemPrompt, userPrompt);
        if (StrUtil.isBlank(llmSuggestion)) {
            // LLM不可用时用规则降级
            llmSuggestion = buildFallbackTextAdvice(occasion, weather, bodyProfile);
        }

        return RecommendationResponse.builder()
                .title("💡 通用穿搭指南")
                .explanation(llmSuggestion)
                .mode("hybrid")
                .followUpQuestion("衣柜还没有衣物哦，要不要先去添加几件？我可以帮你推荐该买什么类型的单品 👗")
                .weatherSummary(weatherSummary)
                .build();
    }

    /**
     * LLM不可用时的二次降级：纯规则文字建议
     */
    private String buildFallbackTextAdvice(String occasion, WeatherVO weather, BodyProfile bodyProfile) {
        StringBuilder sb = new StringBuilder();
        String occiAdvice = switch (occasion) {
            case "商务会议" -> "建议选择剪裁利落的西装套装或衬衫+直筒西裤，颜色以黑、白、灰、深蓝为主，给人专业可信赖的感觉。";
            case "约会" -> "建议穿温柔有女人味的搭配，如碎花裙+开衫、或柔和色系的上衣+半身裙。可以适当露肤增加魅力。";
            case "运动" -> "以舒适透气为主，运动背心+leggings或宽松T恤+短裤都是好选择，鞋子选舒适的运动鞋。";
            case "聚会" -> "可以尝试更大胆的搭配，亮色系、有设计感的上衣配合简单的下装，配上有特色的配饰。";
            case "旅行" -> "舒适耐穿是第一原则，建议阔腿裤/牛仔裤+基础T恤+平底鞋，方便长时间行走。";
            case "面试" -> "整洁得体最重要，简约的衬衫+半身裙/西裤，颜色选稳重的深色系，给面试官留下好印象。";
            default -> "推荐简约日常的搭配，基础款白T恤/衬衫+牛仔裤/半身裙，简单干净又不会出错。";
        };
        sb.append("📌 ").append(occasion).append("穿搭建议：\n").append(occiAdvice).append("\n\n");

        if (weather != null) {
            Integer temp = weather.getTemp();
            String cond = weather.getConditionDesc();
            if (temp != null) {
                if (temp <= 5) sb.append("🧥 天气寒冷(").append(temp).append("℃)，建议穿羽绒服/厚大衣，注意保暖。\n");
                else if (temp <= 15) sb.append("🧥 天气偏凉(").append(temp).append("℃)，建议穿风衣/夹克/毛衣。\n");
                else if (temp <= 25) sb.append("🌸 天气舒适(").append(temp).append("℃)，薄外套+内搭即可，搭配选择较多。\n");
                else sb.append("☀️ 天气炎热(").append(temp).append("℃)，建议穿轻薄透气的衣物，注意防晒。\n");
            }
            if (cond != null && (cond.contains("雨") || cond.contains("雪"))) {
                sb.append("☔ 今日有雨，记得带伞，避免穿易沾水的材质。\n");
            }
        }

        if (bodyProfile != null && bodyProfile.getBodyShape() != null) {
            String shapeAdvice = switch (bodyProfile.getBodyShape()) {
                case "pear" -> "梨形身材：适合A字裙、阔腿裤，突出腰线，弱化下半身。";
                case "apple" -> "苹果形身材：适合V领、直筒剪裁，避免腰部紧身款式。";
                case "hourglass" -> "沙漏形身材：适合收腰设计，展现曲线优势。";
                case "rectangle" -> "矩形身材：适合用腰带制造腰线，增加层次感。";
                case "inverted" -> "倒三角身材：适合弱化肩部线条，强调下半身。";
                default -> "";
            };
            if (!shapeAdvice.isEmpty()) {
                sb.append("\n💃 体型搭配建议：").append(shapeAdvice);
            }
        }

        sb.append("\n\n✨ 小建议：先从基础款开始添置吧！建议优先购买：白衬衫、黑色西裤、牛仔裤、基础T恤、一件百搭外套。");
        return sb.toString();
    }

    private void saveRecommendationRecord(Long userId, RecommendationRequest request,
                                           RecommendationResponse response) {
        RecommendationRecord record = new RecommendationRecord();
        record.setUserId(userId);
        record.setOccasion(request.getOccasion());
        record.setMode(response.getMode());
        record.setResultJson(JSON.toJSONString(response));
        recommendationMapper.insert(record);
    }
}
