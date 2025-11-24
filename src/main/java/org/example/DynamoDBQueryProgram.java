package org.example;

import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.util.HashMap;
import java.util.Map;

public class DynamoDBQueryProgram {

    public static void main(String[] args) {
        // Initialize DynamoDB client
        DynamoDbClient dynamoDb = DynamoDbClient.builder()
                .region(Region.US_EAST_1)
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();

        try {
            // Query items from table
            queryTable(dynamoDb, "ProductInventory", "ProductIdStore", "Banana#Brookefield");
        } finally {
            dynamoDb.close();
        }
    }

    public static void queryTable(DynamoDbClient dynamoDb, String tableName,
                                  String partitionKey, String keyValue) {
        try {
            // Build the query request
            Map<String, AttributeValue> expressionValues = new HashMap<>();
            expressionValues.put(":val", AttributeValue.builder().s(keyValue).build());

            QueryRequest queryRequest = QueryRequest.builder()
                    .tableName(tableName)
                    .keyConditionExpression(partitionKey + " = :val")
                    .expressionAttributeValues(expressionValues)
                    .build();

            // Execute query
            QueryResponse response = dynamoDb.query(queryRequest);

            // Print results
            System.out.println("Query Results:");
            for (Map<String, AttributeValue> item : response.items()) {
                System.out.println("Item:");
                for (Map.Entry<String, AttributeValue> entry : item.entrySet()) {
                    System.out.println("  " + entry.getKey() + ": " +
                            getAttributeValue(entry.getValue()));
                }
                System.out.println();
            }

            System.out.println("Total items found: " + response.count());

        } catch (DynamoDbException e) {
            System.err.println("Error querying table: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Helper method to extract value from AttributeValue
    private static String getAttributeValue(AttributeValue value) {
        if (value.s() != null) return value.s();
        if (value.n() != null) return value.n();
        if (value.bool() != null) return value.bool().toString();
        return value.toString();
    }
}
