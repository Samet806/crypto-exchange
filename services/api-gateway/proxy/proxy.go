package proxy

import (
	"log"
	"net/http"
	"net/http/httputil"
	"net/url"

	"github.com/gin-gonic/gin"
)

func ReverseProxy(target string) gin.HandlerFunc {

	url, err := url.Parse(target)
	if err != nil {
		log.Fatalf("Invalid proxy target URL: %s", target)
	}

	proxy := httputil.NewSingleHostReverseProxy(url)

	// Mevcut director'u al
	originalDirector := proxy.Director

	// Override et
	proxy.Director = func(req *http.Request) {

		// Default behavior çalışsın
		originalDirector(req)

		// DEBUG
		log.Println("Forwarding headers:")
		log.Println("X-User-Id:", req.Header.Get("X-User-Id"))
		log.Println("X-User-Role:", req.Header.Get("X-User-Role"))
	}

	proxy.ErrorHandler = func(
		rw http.ResponseWriter,
		req *http.Request,
		err error,
	) {
		log.Printf("Proxy error: %v", err)

		rw.WriteHeader(http.StatusBadGateway)

		rw.Write([]byte(`{"error":"Service unavailable"}`))
	}

	return func(c *gin.Context) {

		log.Printf(
			"Proxying %s %s -> %s",
			c.Request.Method,
			c.Request.URL.Path,
			target,
		)

		// Burada da debug atalım
		log.Println(
			"Incoming X-User-Id:",
			c.Request.Header.Get("X-User-Id"),
		)

		log.Println(
			"Incoming X-User-Role:",
			c.Request.Header.Get("X-User-Role"),
		)

		proxy.ServeHTTP(c.Writer, c.Request)
	}
}
