package main

import (
	"log"

	"github.com/cryptoexchange/api-gateway/config"
	"github.com/cryptoexchange/api-gateway/middleware"
	"github.com/cryptoexchange/api-gateway/proxy"
	"github.com/gin-gonic/gin"
)

func main() {
	cfg := config.Load()

	router := gin.Default()

	router.GET("/health", func(c *gin.Context) {
		c.JSON(200, gin.H{"status": "UP"})
	})

	router.Any("/api/auth/*path", proxy.ReverseProxy(cfg.UserServiceURL))

	authGroup := router.Group("/api")
	authGroup.Use(middleware.JwtAuth(cfg.JwtSecret))
	{
		authGroup.Any("/users/*path", proxy.ReverseProxy(cfg.UserServiceURL))
		authGroup.Any("/wallets", proxy.ReverseProxy(cfg.WalletServiceURL))
		authGroup.Any("/wallets/*path", proxy.ReverseProxy(cfg.WalletServiceURL))
		authGroup.Any("/orders", proxy.ReverseProxy(cfg.OrderServiceURL))
		authGroup.Any("/orders/*path", proxy.ReverseProxy(cfg.OrderServiceURL))
		authGroup.Any("/trades", proxy.ReverseProxy(cfg.TradeServiceURL))
		authGroup.Any("/trades/*path", proxy.ReverseProxy(cfg.TradeServiceURL))
	}

	log.Printf("Gateway starting on :%s", cfg.Port)
	if err := router.Run(":" + cfg.Port); err != nil {
		log.Fatalf("Failed to start: %v", err)
	}
}
