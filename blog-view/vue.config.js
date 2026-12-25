
module.exports = {
    configureWebpack: {
        resolve: {
            alias: {
                'assets': '@/assets',
                'common': '@/common',
                'components': '@/components',
                'api': '@/api',
                'views': '@/views',
                'plugins': '@/plugins'
            }
        },
        optimization: {
            splitChunks: {
                cacheGroups: {
                    vendor: {
                        test: /[\\/]node_modules[\\/]/,
                        name(module) {
                            const context = module.context || '';
                            const match = context.match(
                                /[\\/]node_modules[\\/]((?:@[^\\/]+[\\/])?[^\\/]+)/
                            );

                            if (!match) {
                                return 'npm.vendor';
                            }

                            const packageName = match[1]
                                .replace(/@/g, '')
                                .replace(/[\\/]/g, '.');

                            return `npm.${packageName}`;
                        },
                        chunks: 'all',
                        enforce: true,
                        priority: 10,
                        minSize: 50000,
                        maxSize: 200000,
                        reuseExistingChunk: true
                    }
                }
            }
        }
    }
};
