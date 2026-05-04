package middleware

import (
	"net/http"
	"strings"

	"github.com/cryptoexchange/api-gateway/auth"
	"github.com/gin-gonic/gin"
)

func JwtAuth(secret string) gin.HandlerFunc {
	return func(c *gin.Context) {
		authHeader := c.GetHeader("Authorization")
		if authHeader == "" {
			c.AbortWithStatusJSON(http.StatusUnauthorized, gin.H{
				"error": "Authorization header required",
			})
			return
		}

		parts := strings.SplitN(authHeader, " ", 2)
		if len(parts) != 2 || parts[0] != "Bearer" {
			c.AbortWithStatusJSON(http.StatusUnauthorized, gin.H{
				"error": "Invalid Authorization header format",
			})
			return
		}

		tokenString := parts[1]

		claims, err := auth.ValidateToken(tokenString, secret)

		if err != nil {
			c.AbortWithStatusJSON(http.StatusUnauthorized, gin.H{
				"error": "Invalid or expired token",
			})
			return
		}

		c.Request.Header.Set("X-User-Id", claims.UserId)
		c.Request.Header.Set("X-User-Role", claims.Role)

		c.Next()
	}
}
