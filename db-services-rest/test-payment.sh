#!/bin/bash

# Fraud Check Payment Processing PoC - Test Script
BASE_URL="http://localhost:8080/api/v1/payments"

echo "=== Fraud Check Payment Processing PoC - Test Script ==="

# Test Case 1: Valid Payment (Should be approved)
echo "Test Case 1: Valid Payment (Should be approved)"
curl -X POST "${BASE_URL}/process" \
  -H "Content-Type: application/json" \
  -d '{
    "transactionId": "550e8400-e29b-41d4-a716-446655440001",
    "payerName": "John Smith",
    "payerBank": "Bank of America",
    "payerCountryCode": "USA",
    "payerAccount": "1234567890",
    "payeeName": "Jane Doe",
    "payeeBank": "BNP Paribas",
    "payeeCountryCode": "FRA",
    "payeeAccount": "0987654321",
    "paymentInstruction": "Loan Repayment",
    "executionDate": "2025-12-31",
    "amount": 1000.00,
    "currency": "USD",
    "creationTimestamp": "2025-07-26T10:00:00Z"
  }'
echo ""

# Test Case 2: Blacklisted Payer Name (Should be rejected)
echo "Test Case 2: Blacklisted Payer Name (Should be rejected)"
curl -X POST "${BASE_URL}/process" \
  -H "Content-Type: application/json" \
  -d '{
    "transactionId": "550e8400-e29b-41d4-a716-446655440002",
    "payerName": "Mark Imaginary",
    "payerBank": "Bank of America",
    "payerCountryCode": "USA",
    "payerAccount": "1234567890",
    "payeeName": "Jane Doe",
    "payeeBank": "BNP Paribas",
    "payeeCountryCode": "FRA",
    "payeeAccount": "0987654321",
    "paymentInstruction": "Loan Repayment",
    "executionDate": "2025-12-31",
    "amount": 1000.00,
    "currency": "USD",
    "creationTimestamp": "2025-07-26T10:00:00Z"
  }'
echo ""

echo "=== Test Summary ==="
echo "Test Case 1: Valid payment - Should be APPROVED"
echo "Test Case 2: Blacklisted payer name - Should be REJECTED" 