# Useful Commands

## Format & Lint (`user-service`)

Chạy từ thư mục gốc (`energy-project`):

```bash
# Kiểm tra format
./user-service/mvnw -f user-service/pom.xml spotless:check

# Tự động fix format
./user-service/mvnw -f user-service/pom.xml spotless:apply
```

Hoặc nếu đang đứng trong thư mục `user-service`:

```bash
./mvnw spotless:check
./mvnw spotless:apply
```

## Git Pre-commit Hook

Kích hoạt hook dùng chung (chạy 1 lần sau khi clone repo):

```bash
git config core.hooksPath .githooks
```
