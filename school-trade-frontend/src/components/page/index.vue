<template>
    <div class="idle-market">
        <app-head></app-head>
        <app-body>
            <div class="market-container">
                <!-- 分类标签页 - 移除了底部白线 -->
                <div class="category-tabs">
                    <el-tabs 
                        v-model="labelName" 
                        type="card" 
                        @tab-click="handleClick"
                    >
                        <el-tab-pane label="全部" name="0"></el-tab-pane>
                        <el-tab-pane label="数码" name="1"></el-tab-pane>
                        <el-tab-pane label="家电" name="2"></el-tab-pane>
                        <el-tab-pane label="户外" name="3"></el-tab-pane>
                        <el-tab-pane label="图书" name="4"></el-tab-pane>
                        <el-tab-pane label="其他" name="5"></el-tab-pane>
                    </el-tabs>
                </div>

                <!-- 商品展示区 -->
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
        name: "IdleMarket",
        components: {
            AppHead,
            AppBody,
            AppFoot
        },
        data() {
            return {
                labelName: '0',
                idleList: [],
                currentPage: 1,
                totalItem: 1
            };
        },
        created() {
            this.findIdleTiem(1)
        },
        watch: {
            $route(to, from) {
                this.labelName = to.query.labelName;
                let val = parseInt(to.query.page) ? parseInt(to.query.page) : 1;
                this.currentPage = parseInt(to.query.page) ? parseInt(to.query.page) : 1;
                this.findIdleTiem(val);
            }
        },
        methods: {
            findIdleTiem(page) {
                const loading = this.$loading({
                    lock: true,
                    text: '加载数据中',
                    spinner: 'el-icon-loading',
                    background: 'rgba(0, 0, 0, 0.5)'
                });
                
                const apiCall = this.labelName > 0 
                    ? this.$api.findIdleTiemByLable({
                        idleLabel: this.labelName,
                        page: page,
                        nums: 8
                    })
                    : this.$api.findIdleTiem({
                        page: page,
                        nums: 8
                    });

                apiCall.then(res => {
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
            handleClick() {
                this.$router.replace({query: {page: 1, labelName: this.labelName}});
            },
            handleCurrentChange(val) {
                this.$router.replace({query: {page: val, labelName: this.labelName}});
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

.category-tabs {
    margin-bottom: 20px;
}

/* 移除分类标签下方的白线 */
.category-tabs .el-tabs__nav-wrap::after {
    display: none !important;
}

.category-tabs .el-tabs--card>.el-tabs__header {
    border-bottom: none;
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

/* 移除图片上的价格标签 */
/* .price-tag {
    position: absolute;
    bottom: 10px;
    left: 10px;
    background: rgba(255, 0, 0, 0.8);
    color: white;
    padding: 3px 8px;
    border-radius: 4px;
    font-weight: bold;
    font-size: 14px;
} */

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

/* 新增价格区域样式 */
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
    justify-content: flex-end; /* 整体靠右 */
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