#!/bin/bash

USERNAME="user$(date +%s)"
PASSWORD="12345"
ROLE="USER"

echo "🔄 Регистрация: $USERNAME"
curl -X POST http://localhost:8080/api/auth/register \
  -d "username=$USERNAME&password=$PASSWORD&role=$ROLE"

echo -e "\n🔑 Логин..."
RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -d "username=$USERNAME&password=$PASSWORD")

TOKEN=$(echo $RESPONSE | grep -o '"token":"[^"]*' | cut -d'"' -f4)
echo "Token: $TOKEN"

echo -e "\n📩 Генерация OTP..."
curl -X POST http://localhost:8080/api/user/generate-otp \
  -H "Authorization: Bearer $TOKEN" \
  -d ""

echo -e "\n⏳ Найдите код в Telegram / email / SMPPSim / otp_codes.log"
echo "После получения кода введите его:"
read CODE

echo -e "\n✅ Валидация кода: $CODE"
curl -X POST http://localhost:8080/api/user/validate-otp \
  -d "code=$CODE"

echo -e "\n🔁 Повторная валидация (должна провалиться):"
curl -X POST http://localhost:8080/api/user/validate-otp \
  -d "code=$CODE"