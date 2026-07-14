const TerserPlugin = require('terser-webpack-plugin')

module.exports = {
  productionSourceMap: false,
  chainWebpack: config => {
    // 路由已经懒加载，关闭 prefetch 避免首屏空闲时把所有页面 chunk 都提前拉下来。
    config.plugins.delete('prefetch')
  },
  configureWebpack: {
    output: {
      filename: 'js/[name].[contenthash:8].js',
      chunkFilename: 'js/[name].[contenthash:8].js'
    },
    performance: {
      hints: false
    },
    optimization: {
      runtimeChunk: 'single',
      splitChunks: {
        chunks: 'all',
        minSize: 20000,
        maxInitialRequests: 8,
        maxAsyncRequests: 10,
        cacheGroups: {
          vue: {
            test: /[\\/]node_modules[\\/](vue|vue-router)[\\/]/,
            name: 'vendor-vue',
            priority: 30,
            enforce: true
          },
          vant: {
            test: /[\\/]node_modules[\\/]vant[\\/]/,
            name: 'vendor-vant',
            priority: 25,
            enforce: true
          },
          axios: {
            test: /[\\/]node_modules[\\/](axios|dayjs)[\\/]/,
            name: 'vendor-utils',
            priority: 20,
            enforce: true
          }
        }
      },
      minimize: true,
      minimizer: [
        new TerserPlugin({
          terserOptions: {
            compress: {
              drop_console: true,
              drop_debugger: true
            },
            format: {
              comments: false
            }
          },
          extractComments: false,
          parallel: true
        })
      ]
    }
  },
  devServer: {
    allowedHosts: 'all',
    historyApiFallback: true,
    proxy: {
      '/api': {
        target: 'http://127.0.0.1:8080/api',
        changeOrigin: true,
        pathRewrite: { '^/api': '' }
      }
    }
  },
  css: {}
}
