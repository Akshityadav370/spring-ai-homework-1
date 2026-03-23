package com.spring_ai_homework_1.spring_ai_homework_1.tool;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
@RequiredArgsConstructor
public class StockTraderAgent {

    @Tool(
            name = "get_stock_price",
            description = "Get price of the stock"
    )
    public double getStockPrice(
            @ToolParam(description = "Name of the stock")
            String ticker) {
        System.out.println("gettting the stock price");
        double min = 100.0;
        double max = 1000.0; // The upper bound is exclusive

        // Create a Random object
        Random random = new Random();

        // Generate a random double within the range
        // Formula: min + (max - min) * random.nextDouble()
        return min + (max - min) * random.nextDouble();
    }

    @Tool(
            name = "buy_stocks",
            description = "buy y quantity of x stocks"
    )
    public String buyStocks(
            @ToolParam(description = "Name of the stock")
            String x,
            @ToolParam(description = "Quantity of the stock")
            int y) {
        System.out.println("Buying the stocks "+ x+" "+y);
        return "Bought "+x+" stocks of "+y+" quantity";
    }
}
