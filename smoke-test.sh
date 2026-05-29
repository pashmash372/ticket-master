# 1. Register a customer
curl -s -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"alice@test.com","password":"Pass@1234","fullName":"Alice"}' | jq

# 2. Login
TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"alice@test.com","password":"Pass@1234"}' | jq -r '.accessToken')

# 3. Profile
curl -s http://localhost:8080/users/me -H "Authorization: Bearer $TOKEN" | jq

# 4. Admin login & promote
ADMIN_TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@ticketmaster.local","password":"Admin@12345"}' | jq -r '.accessToken')

ALICE_ID=$(curl -s http://localhost:8080/users/me -H "Authorization: Bearer $TOKEN" | jq -r '.id')

curl -s -X PATCH "http://localhost:8080/admin/users/$ALICE_ID/role" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"role":"ORGANIZER"}' | jq