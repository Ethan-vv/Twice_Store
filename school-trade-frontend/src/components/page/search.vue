<template>
    <div class="idle-market">
        <app-head :searchInput="searchValue"></app-head>
        <app-body>
            <div class="market-container">
                <div style="text-align: center;color: #555555;padding: 20px;" v-if="idleList.length===0">暂无匹配的二手物品</div>
                <div class="idle-items">
                    <el-row :gutter="20">
                        <el-col :span="6" v-for="(idle,index) in idleList" :key="index">
                            <div class="idle-card" @click="toDetails(idle)">
                                <div class="card-image">
                                    <el-image
                                        :src="idle.imgUrl"
                                        fit="cover"
                                        class="idle-image"
                                    >
                                        <div slot="error" class="image-error">
                                            <i class="el-icon-picture-outline"></i>
                                            <span>暂无图片</span>
                                        </div>
                                        <div slot="placeholder" class="image-loading">
                                            <i class="el-icon-loading"></i>
                                        </div>
                                    </el-image>
                                </div>
                                <div class="card-content">
                                    <div class="idle-title">{{idle.idleName}}</div>
                                    <div class="price-section">
                                        <span class="price">￥{{idle.idlePrice}}</span>
                                        <span class="location">
                                            <i class="el-icon-location-outline"></i>
                                            {{idle.idlePlace}}
                                        </span>
                                    </div>
                                    <div class="seller-info">
                                        <el-avatar 
                                            :size="24" 
                                            :src="idle.user.avatar"
                                            class="seller-avatar"
                                        >{{idle.user.nickname ? idle.user.nickname[0] : 'U'}}</el-avatar>
                                        <span class="seller-name">{{idle.user.nickname}}</span>
                                    </div>
                                </div>
                            </div>
                        </el-col>
                    </el-row>
                </div>

                <!-- 分页 -->
                <div class="pagination">
                    <el-pagination
                        background
                        @current-change="handleCurrentChange"
                        :current-page.sync="currentPage"
                        :page-size="8"
                        layout="prev, pager, next, jumper"
                        :total="totalItem"
                    >
                    </el-pagination>
                </div>
            </div>
            <app-foot></app-foot>
        </app-body>
    </div>
</template>

<script>
    import AppHead from '../common/AppHeader.vue';
    import AppBody from '../common/AppPageBody.vue'
    import AppFoot from '../common/AppFoot.vue'

    export default {
        name: "search",
        components: {
            AppHead,
            AppBody,
            AppFoot
        },
        data() {
            return {
                idleList: [],
                currentPage: 1,
                searchValue: '',
                totalItem:1
            };
        },
        created() {
            this.findIdleTiem(1, this.$route.query.searchValue);
            this.searchValue = this.$route.query.searchValue;
        },
        watch: {
            $route(to, from) {
                this.searchValue = to.query.searchValue;
                this.findIdleTiem(to.query.page, to.query.searchValue);
            }
        },
        methods: {
            findIdleTiem(page, findValue) {
                const loading = this.$loading({
                    lock: true,
                    text: '加载数据中',
                    spinner: 'el-icon-loading',
                    background: 'rgba(0, 0, 0, 0.5)'
                });
                
                this.$api.findIdleTiem({
                    page: page,
                    nums: 8,
                    findValue: findValue
                }).then(res => {
                    let list = res.data.list;
                    list.forEach(item => {
                        item.timeStr = item.releaseTime.substring(0, 10) + " " + item.releaseTime.substring(11, 19);
                        let pictureList = JSON.parse(item.pictureList);
                        item.imgUrl = pictureList.length > 0 ? pictureList[0] : '';
                    });
                    this.idleList = list;
                    this.totalItem = res.data.count;
                }).catch(e => {
                    this.$message.error('加载数据失败');
                    console.error(e);
                }).finally(() => {
                    loading.close();
                });
            },
            handleCurrentChange(val) {
                this.$router.replace({query: {page: val, searchValue: this.searchValue}});
            },
            toDetails(idle) {
                this.$router.push({path: '/details', query: {id: idle.id}});
            }
        }
    }
</script>

<style scoped>
.idle-market {
    background-color: #f5f7fa;
    min-height: 100vh;
}

.market-container {
    padding: 20px;
    max-width: 1200px;
    margin: 0 auto;
}

.idle-items {
    margin: 20px 0;
}

.idle-card {
    background: #fff;
    border-radius: 4px;
    overflow: hidden;
    margin-bottom: 20px;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
    transition: all 0.3s ease;
    cursor: pointer;
}

.idle-card:hover {
    transform: translateY(-3px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.card-image {
    position: relative;
    height: 180px;
    overflow: hidden;
}

.idle-image {
    width: 100%;
    height: 100%;
    transition: transform 0.5s;
}

.idle-card:hover .idle-image {
    transform: scale(1.05);
}

.image-error, .image-loading {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    width: 100%;
    height: 100%;
    background: #f5f7fa;
    color: #909399;
}

.image-error i, .image-loading i {
    font-size: 24px;
    margin-bottom: 5px;
}

.image-loading i {
    color: #409EFF;
    animation: rotating 2s linear infinite;
}

@keyframes rotating {
    from { transform: rotate(0deg); }
    to { transform: rotate(360deg); }
}

.card-content {
    padding: 12px;
}

.idle-title {
    font-size: 16px;
    font-weight: 600;
    margin-bottom: 8px;
    color: #333;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
    text-overflow: ellipsis;
    height: 44px;
    line-height: 22px;
    transition: color 0.3s;
}

.idle-card:hover .idle-title {
    color: #409EFF;
}

.price-section {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin: 8px 0;
}

.price {
    color: #ff0036;
    font-size: 18px;
    font-weight: bold;
}

.location {
    font-size: 12px;
    color: #999;
    display: flex;
    align-items: center;
}

.location i {
    margin-right: 3px;
}

.seller-info {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    font-size: 12px;
    color: #666;
    padding-top: 8px;
    border-top: 1px solid #f0f0f0;
}

.seller-avatar {
    margin-right: 5px;
}

.seller-name {
    max-width: 100px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.pagination {
    margin-top: 20px;
    text-align: center;
}

@media (max-width: 768px) {
    .market-container {
        padding: 10px;
    }
    
    .idle-card {
        margin-bottom: 15px;
    }
    
    .card-image {
        height: 140px;
    }
    
    .card-content {
        padding: 8px;
    }
    
    .idle-title {
        font-size: 14px;
        height: 36px;
        line-height: 18px;
    }
    
    .price {
        font-size: 16px;
    }
}
</style>