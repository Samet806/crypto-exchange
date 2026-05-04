package config

import (
	"log"
	"os"

	"github.com/joho/godotenv"
)

type Config struct {
	Port             string
	JwtSecret        string
	UserServiceURL   string
	WalletServiceURL string
	OrderServiceURL  string
	TradeServiceURL  string
}

func Load() *Config {
	// Dev'de .env yükle, prod'da yoksa devam et
	if err := godotenv.Load(); err != nil {
		log.Println(".env file not found, using environment variables")
	}

	return &Config{
		Port:             getEnv("GATEWAY_PORT", "8079"),
		JwtSecret:        getEnvRequired("JWT_SECRET"),
		UserServiceURL:   getEnv("USER_SERVICE_URL", "http://user-service:8081"),
		WalletServiceURL: getEnv("WALLET_SERVICE_URL", "http://wallet-service:8083"),
		OrderServiceURL:  getEnv("ORDER_SERVICE_URL", "http://order-service:8085"),
		TradeServiceURL:  getEnv("TRADE_SERVICE_URL", "http://trade-service:8084"),
	}
}

func getEnv(key, defaultValue string) string {
	if value := os.Getenv(key); value != "" {
		return value
	}
	return defaultValue
}

func getEnvRequired(key string) string {
	value := os.Getenv(key)
	if value == "" {
		log.Fatalf("Required environment variable %s is not set", key)
	}
	return value
}
