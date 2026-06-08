const path = require('path')

module.exports = {
  // Uni-app CLI 期望源码在 src/
  pages: {
    index: {
      entry: 'src/main.js'
    }
  },
  devServer: {
    port: 8060,
    host: '0.0.0.0',
    proxy: {
      '/portal': {
        target: 'http://localhost:8085',
        changeOrigin: true
      }
    }
  },
  chainWebpack: config => {
    config.resolve.alias
      .set('@', path.resolve(__dirname, 'src'))
  }
}
