package rubiumwebsite.com.Service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatService {

    private static final int MAX_CACHE_ENTRIES = 200;

    private static final Map<String, String> INSTANT_REPLIES = Map.ofEntries(
            Map.entry("hi", "Hi! Welcome to Rubium AI. Ask me about our 11 engineering services, interactive Labs prototypes, delivery timelines, or booking a discovery call."),
            Map.entry("hello", "Hello! I'm the Rubium AI assistant. How can I help you with AI engineering, software development, or automation today?"),
            Map.entry("hey", "Hey there! How can Rubium AI help your team today?"),
            Map.entry("what services does rubium ai provide",
                    "Rubium AI provides 11 core capabilities:\n"
                            + "AI engineering\n"
                            + "AI agents\n"
                            + "Automation\n"
                            + "Web development\n"
                            + "Mobile applications\n"
                            + "SaaS development\n"
                            + "UI / UX design\n"
                            + "Enterprise software\n"
                            + "Cloud solutions\n"
                            + "DevOps\n"
                            + "Data engineering\n\n"
                            + "Explore each service at https://rubiumai.com/services or book a discovery call at https://rubiumai.com/contact."),
            Map.entry("tell me about ai chatbot development",
                    "Rubium AI builds AI agents and conversational assistants that connect to your approved knowledge base, ticketing tools, and customer records. Teammates can review and approve drafts before replies go out. You can try a simulated support routing demo at https://rubiumai.com/labs#agent."),
            Map.entry("what can rubium ai automate",
                    "Rubium AI automates multi-step operational workflows: validating incoming requests, routing tickets to the right owner, drafting support replies for review, syncing CRM/internal systems, and sending SLA reminders until resolution.")
    );

    private final ChatClient chatClient;
    private final Map<String, String> quickCache = new ConcurrentHashMap<>();

    public ChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public Optional<String> getInstantReply(String message) {
        String normalized = normalize(message);
        if (INSTANT_REPLIES.containsKey(normalized)) {
            return Optional.of(INSTANT_REPLIES.get(normalized));
        }
        return Optional.ofNullable(quickCache.get(normalized));
    }

    public String chatResponse(String message, String conversationId) {
        Optional<String> instant = getInstantReply(message);
        if (instant.isPresent()) {
            return instant.get();
        }

        String reply = chatClient
                .prompt()
                .user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();

        cacheIfShortQuery(message, reply);
        return reply;
    }

    public Flux<String> streamChatResponse(String message, String conversationId) {
        return chatClient
                .prompt()
                .user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
                .stream()
                .content();
    }

    private void cacheIfShortQuery(String message, String reply) {
        if (reply == null || reply.isBlank()) {
            return;
        }
        String normalized = normalize(message);
        if (normalized.length() <= 90 && quickCache.size() < MAX_CACHE_ENTRIES) {
            quickCache.putIfAbsent(normalized, reply);
        }
    }

    private String normalize(String message) {
        if (message == null) {
            return "";
        }
        return message
                .trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("[?!.]+$", "")
                .replaceAll("\\s+", " ");
    }
}
