module.exports = {
  devServer: {
    port: 8090,
    host: '0.0.0.0',
    proxy: {
      '/sso':       { target: 'http://localhost:8085', changeOrigin: true },
      '/home':      { target: 'http://localhost:8085', changeOrigin: true },
      '/product':   { target: 'http://localhost:8085', changeOrigin: true },
      '/cart':      { target: 'http://localhost:8085', changeOrigin: true },
      '/order':     { target: 'http://localhost:8085', changeOrigin: true },
      '/return':    { target: 'http://localhost:8085', changeOrigin: true },
      '/member':    { target: 'http://localhost:8085', changeOrigin: true },
      '/alipay':    { target: 'http://localhost:8085', changeOrigin: true },
      '/chat':      { target: 'http://localhost:8085', changeOrigin: true },
      '/api/chat':  { target: 'http://localhost:9900',  changeOrigin: true }
    }
  }
}
