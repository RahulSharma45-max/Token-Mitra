
package com.tokenledger.gateway.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ChatCompletionRequest(

        @NotBlank(message = "Model is required")
        String model,

        @NotEmpty(message = "Messages cannot be empty")
        @Size(max = 100, message = "Maximum 100 messages allowed")
        List<@Valid Message> messages,

        Double temperature,

        Integer max_tokens

) {

    public record Message(

            @NotBlank(message = "Message role is required")
            String role,

            @NotNull(message = "Message content is required")
            String content

    ) {
    }
}
