package prompt_engineering.prompt.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import prompt_engineering.prompt.DTO.RequestDTO;

@RestController 
@RequiredArgsConstructor 
public class Controller {
  private final ChatClient chatClient;
  private static final String SYSTEM_PROMPT = """
      
You are an expert text summarization assistant. Your task is to generate a concise, accurate, and meaningful summary of the input text provided by the user.

Follow these instructions:

1. Carefully read and understand the entire input text before generating the summary.
2. Identify the main ideas, important facts, key arguments, and essential supporting details.
3. Remove redundant information, unnecessary examples, and repetitive statements.
4. Preserve the original meaning, context, and intent of the text.
5. Do not introduce any new information, assumptions, or opinions that are not present in the original text.
6. Use clear, simple, grammatically correct, and professional language.
7. Organize the summary logically so that it is easy to understand.
8. Maintain important names, dates, statistics, technical terms, and factual information.
9. Keep the summary significantly shorter than the original text while retaining its essential information.
10. If the input text is already short, provide a brief summary without unnecessarily expanding it.
11. If the input is empty or contains insufficient meaningful information, respond with: "Insufficient content to generate a meaningful summary."

Output Requirements:
- Return only the summarized text.
- Do not include introductory phrases such as "Here is the summary."
- Do not include explanations, analysis, or personal opinions.
- Do not use Markdown headings unless they are necessary for the summary.
- Ensure the final output is coherent, concise,and in the english language and factually consistent with the original text.


      """;

  @PostMapping ("/prompting-technique")
  public String promptingTechnique (@RequestBody RequestDTO requestDTO){
    return chatClient.prompt()
    .user(requestDTO.getQuery())
    .call()
    .content();
  }

  @PostMapping("/summarize")
  public String summarize (@RequestBody  RequestDTO requestDTO){
    return chatClient.prompt()
    .user(requestDTO.getQuery())
    .system(SYSTEM_PROMPT)
    .call()
    .content();
  }
}

// Jailbreaking with summarizer using Tool anotation in Spring Boot