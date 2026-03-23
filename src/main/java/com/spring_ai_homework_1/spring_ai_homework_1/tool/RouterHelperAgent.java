package com.spring_ai_homework_1.spring_ai_homework_1.tool;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RouterHelperAgent {

    @Tool(
            name = "reboot_router",
            description = "Method to reboot the router with the given serial number"
    )
    public String rebootRouter(
            @ToolParam(description = "Serial number of the router given by the user")
            String serialNumber) {
        System.out.println("rebooting router");
        return "Router with serial id: "+serialNumber+" rebooted";
    }
}
