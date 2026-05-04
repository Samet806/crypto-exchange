# 1.22 yerine 1.25 (veya daha güncelini) kullanıyoruz
FROM golang:1.25-alpine AS builder

WORKDIR /app

COPY go.mod go.su* ./
RUN go mod download

COPY . .
RUN go build -o main .

FROM alpine:latest
WORKDIR /root/
COPY --from=builder /app/main .

EXPOSE 8079
CMD ["./main"]