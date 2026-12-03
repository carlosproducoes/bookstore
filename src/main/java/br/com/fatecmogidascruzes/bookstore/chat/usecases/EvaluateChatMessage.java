package br.com.fatecmogidascruzes.bookstore.chat.usecases;

import br.com.fatecmogidascruzes.bookstore.core.exceptions.NotFoundException;
import br.com.fatecmogidascruzes.bookstore.chat.entities.ChatMessage;
import br.com.fatecmogidascruzes.bookstore.chat.repositories.ChatMessageRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class EvaluateChatMessage {

    @Value("${ai.auto-retrain-feedback-threshold:5}")
    private int autoRetrainVolumeThreshold;

    private final ChatMessageRepository chatMessageRepository;
    private final TrainRecommendationModel trainRecommendationModel;

    public EvaluateChatMessage(
            ChatMessageRepository chatMessageRepository,
            TrainRecommendationModel trainRecommendationModel
    ) {
        this.chatMessageRepository = chatMessageRepository;
        this.trainRecommendationModel = trainRecommendationModel;
    }

    @Transactional
    public Map<String, Object> execute(Long messageId, String feedbackValue, Long customerId) {
        ChatMessage message = chatMessageRepository.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("Mensagem não encontrada: " + messageId));

        String normalized = "UNHELPFUL".equalsIgnoreCase(feedbackValue) ? "UNHELPFUL" : "HELPFUL";
        message.setFeedback(normalized);
        message.setFeedbackAt(LocalDateTime.now());
        chatMessageRepository.save(message);

        long totalFeedbacks = chatMessageRepository.countByFeedbackIsNotNull();
        long newFeedbacksSinceLastTrain = Math.max(0, totalFeedbacks - trainRecommendationModel.getLastTrainedFeedbackCount());
        boolean autoRetrained = false;

        // Gatilho automático por volume: a cada N novos feedbacks (parametrizado via AI_AUTO_RETRAIN_FEEDBACK_THRESHOLD)
        if (newFeedbacksSinceLastTrain >= autoRetrainVolumeThreshold) {
            trainRecommendationModel.train("AUTO_VOLUME_" + autoRetrainVolumeThreshold + "_FEEDBACKS");
            autoRetrained = true;
            newFeedbacksSinceLastTrain = 0;
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("messageId", message.getId());
        result.put("feedback", message.getFeedback());
        result.put("feedbackAt", message.getFeedbackAt().toString());
        result.put("autoRetrained", autoRetrained);
        result.put("feedbacksSinceLastTrain", newFeedbacksSinceLastTrain);
        result.put("autoRetrainThreshold", autoRetrainVolumeThreshold);
        result.put("trainingStatus", trainRecommendationModel.getTrainingStatus(customerId));
        return result;
    }
}
