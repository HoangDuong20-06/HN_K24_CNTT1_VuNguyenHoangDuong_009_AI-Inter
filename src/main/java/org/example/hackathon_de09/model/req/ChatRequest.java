package org.example.hackathon_de09.model.req;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class ChatRequest {
    private Long conversationId;
    private String message;
}
