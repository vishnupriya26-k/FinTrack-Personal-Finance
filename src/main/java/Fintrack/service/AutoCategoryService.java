
package Fintrack.service;

import org.springframework.stereotype.Service;

@Service
public class AutoCategoryService {

    public String suggestCategory(String description, String type) {

        if (description == null) {
            return "Other";
        }

        String text = description.toLowerCase();

        if ("INCOME".equalsIgnoreCase(type)) {
            if (text.contains("salary")) return "Salary";
            if (text.contains("freelance")) return "Freelance";
            if (text.contains("business")) return "Business";
            return "Other Income";
        }

        if (text.contains("swiggy") ||
            text.contains("zomato") ||
            text.contains("restaurant") ||
            text.contains("food")) {
            return "Food";
        }

        if (text.contains("uber") ||
            text.contains("ola") ||
            text.contains("bus") ||
            text.contains("train") ||
            text.contains("petrol")) {
            return "Transport";
        }

        if (text.contains("electricity") ||
            text.contains("water bill") ||
            text.contains("internet") ||
            text.contains("recharge")) {
            return "Utilities";
        }

        if (text.contains("amazon") ||
            text.contains("flipkart") ||
            text.contains("shopping")) {
            return "Shopping";
        }

        if (text.contains("hospital") ||
            text.contains("medical") ||
            text.contains("pharmacy")) {
            return "Healthcare";
        }

        return "Other";
    }
}
