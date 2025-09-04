<template>
    <div class="order-detail-container">
        <app-head></app-head>
        <app-body>
            <div class="order-content">
                <!-- 商品信息区域 -->
                <div class="order-section idle-info-section" @click="toDetails(orderInfo.idleItem.id)">
                    <div class="section-header">
                        <span class="section-title">{{orderInfo.userId==userId?'买到的':'卖出的'}}商品</span>
                    </div>
                    <div class="idle-info-content">
                        <el-image class="idle-image" :src="orderInfo.idleItem.imgUrl" fit="cover">
                            <div slot="error" class="image-error">
                                <i class="el-icon-picture-outline"></i>
                            </div>
                        </el-image>
                        <div class="idle-text-info">
                            <h3 class="idle-name">{{orderInfo.idleItem.idleName}}</h3>
                            <div class="idle-price">¥{{orderInfo.orderPrice}}</div>
                        </div>
                    </div>
                </div>

                <!-- 地址信息区域 -->
                <div class="order-section address-section" 
                     :class="{'clickable': orderInfo.userId==userId&&orderInfo.orderStatus===0}"
                     @click="selectAddressDialog">
                    <div class="section-header">
                        <span class="section-title">收货地址</span>
                        <el-button v-if="!addressInfo.detailAddress && orderInfo.userId==userId&&orderInfo.orderStatus===0" 
                                  type="primary" size="small" plain>选择地址</el-button>
                    </div>
                    <div class="address-content" v-if="addressInfo.detailAddress">
                        <div class="address-person">
                            <span class="name">{{addressInfo.consigneeName}}</span>
                            <span class="phone">{{addressInfo.consigneePhone}}</span>
                        </div>
                        <div class="address-detail">{{addressInfo.detailAddress}}</div>
                    </div>
                    <div class="empty-address" v-else>
                        <i class="el-icon-warning-outline"></i>
                        <span>尚未选择收货地址</span>
                    </div>
                </div>

                <!-- 订单信息区域 -->
                <div class="order-section info-section">
                    <div class="section-header">
                        <span class="section-title">订单信息</span>
                        <el-tag :type="getStatusTagType(orderInfo.orderStatus)" size="small">
                            {{orderStatus[orderInfo.orderStatus]}}
                        </el-tag>
                    </div>
                    <div class="info-grid">
                        <div class="info-item">
                            <span class="info-label">订单编号：</span>
                            <span class="info-value">{{orderInfo.orderNumber}}</span>
                        </div>
                        <div class="info-item">
                            <span class="info-label">支付状态：</span>
                            <span class="info-value" :class="{'paid': orderInfo.paymentStatus===1}">
                                {{orderInfo.paymentStatus===0?'未支付':'已支付'}}
                            </span>
                        </div>
                        <div class="info-item">
                            <span class="info-label">支付方式：</span>
                            <span class="info-value">{{orderInfo.paymentWay || '暂无'}}</span>
                        </div>
                        <div class="info-item">
                            <span class="info-label">创建时间：</span>
                            <span class="info-value">{{formatTime(orderInfo.createTime)}}</span>
                        </div>
                        <div class="info-item" v-if="orderInfo.paymentTime">
                            <span class="info-label">支付时间：</span>
                            <span class="info-value">{{formatTime(orderInfo.paymentTime)}}</span>
                        </div>
                    </div>
                </div>

                <!-- 操作按钮区域 -->
                <div class="action-buttons">
                    <el-button v-if="userId==orderInfo.userId&&orderInfo.orderStatus===0" 
                              type="danger" plain @click="changeOrderStatus(4,orderInfo)">
                        <i class="el-icon-close"></i> 取消订单
                    </el-button>
                    <el-button v-if="userId==orderInfo.userId&&orderInfo.orderStatus===0" 
                              type="primary" plain @click="changeOrderStatus(1,orderInfo)">
                        <i class="el-icon-s-finance"></i> 立即支付
                    </el-button>
                    <el-button v-if="userId==orderInfo.idleItem.userId&&orderInfo.orderStatus===1" 
                              type="primary" plain @click="changeOrderStatus(2,orderInfo)">
                        <i class="el-icon-truck"></i> 发货
                    </el-button>
                    <el-button v-if="userId==orderInfo.userId&&orderInfo.orderStatus===2" 
                              type="success" plain @click="changeOrderStatus(3,orderInfo)">
                        <i class="el-icon-circle-check"></i> 确认收货
                    </el-button>
                </div>

                <!-- 地址选择对话框 -->
                <el-dialog title="选择收货地址" :visible.sync="addressDialogVisible" width="800px">
                    <el-table :data="addressData" stripe style="width: 100%">
                        <el-table-column prop="consigneeName" label="收货人" width="120"></el-table-column>
                        <el-table-column prop="consigneePhone" label="手机号" width="140"></el-table-column>
                        <el-table-column prop="detailAddressText" label="收货地址"></el-table-column>
                        <el-table-column label="操作" width="120">
                            <template slot-scope="scope">
                                <el-button size="mini" type="primary" 
                                          @click="selectAddress(scope.$index, scope.row)">选择</el-button>
                            </template>
                        </el-table-column>
                    </el-table>
                </el-dialog>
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
        name: "order",
        components: {
            AppHead,
            AppBody,
            AppFoot
        },
        data() {
            return {
                addressDialogVisible: false,
                addressData: [],
                orderStatus: ['待付款', '待发货', '待收货', '已完成', '已取消'],
                orderInfo: {
                    createTime: "",
                    id: 0,
                    idleId: 0,
                    idleItem: {
                        id: '',
                        idleName: '',
                        idleDetails: '',
                        pictureList: [],
                        idlePrice: 0,
                        idlePlace: '',
                        idleLabel: '',
                        idleStatus: -1,
                        userId: '',
                    },
                    orderNumber: "",
                    orderPrice: 0,
                    orderStatus: 0,
                    paymentStatus: 0,
                    paymentTime: "",
                    paymentWay: "",
                    userId: 0
                },
                addressInfo: {
                    id: '',
                    update: false,
                    consigneeName: '',
                    consigneePhone: '',
                    detailAddress: ''
                },
                userId: ''
            };
        },
        created() {
            this.userId = this.getCookie('shUserId');
            let orderId = this.$route.query.id;
            this.$api.getOrder({
                id: orderId
            }).then(res => {
                if (res.status_code === 1) {
                    if (res.data.idleItem) {
                        let imgList = JSON.parse(res.data.idleItem.pictureList);
                        res.data.idleItem.imgUrl = imgList.length > 0 ? imgList[0] : '';
                    } else {
                        res.data.idleItem = {
                            idleName: '',
                            imgUrl: ''
                        }
                    }
                    this.orderInfo = res.data;
                    this.$api.getOrderAddress({
                        orderId: this.orderInfo.id
                    }).then(res => {
                        if (res.data) {
                            this.addressInfo = res.data;
                            this.addressInfo.update = true;
                        } else {
                            this.getAddressData();
                        }
                    })
                }
            })
        },
        methods: {
            getCookie(cname) {
                var name = cname + "=";
                var ca = document.cookie.split(';');
                for (var i = 0; i < ca.length; i++) {
                    var c = ca[i].trim();
                    if (c.indexOf(name) === 0) return c.substring(name.length, c.length);
                }
                return "0";
            },
            toDetails(id) {
                this.$router.replace({ path: 'details', query: { id: id } });
            },
            selectAddressDialog() {
                if (this.orderInfo.userId == this.userId && this.orderInfo.orderStatus === 0) {
                    this.addressDialogVisible = true;
                    if (this.addressData.length === 0) {
                        this.getAddressData();
                    }
                }
            },
            getAddressData() {
                this.$api.getAddress().then(res => {
                    if (res.status_code === 1) {
                        let data = res.data;
                        for (let i = 0; i < data.length; i++) {
                            data[i].detailAddressText = data[i].provinceName + data[i].cityName + data[i].regionName + data[i].detailAddress;
                        }
                        this.addressData = data;
                        if (!this.addressInfo.update) {
                            for (let i = 0; i < data.length; i++) {
                                if (data[i].defaultFlag) {
                                    this.selectAddress(i, data[i]);
                                }
                            }
                        }
                    }
                })
            },
            selectAddress(index, item) {
                this.addressDialogVisible = false;
                this.addressInfo.consigneeName = item.consigneeName;
                this.addressInfo.consigneePhone = item.consigneePhone;
                this.addressInfo.detailAddress = item.detailAddressText;
                
                if (this.addressInfo.update) {
                    this.$api.updateOrderAddress({
                        id: this.addressInfo.id,
                        consigneeName: item.consigneeName,
                        consigneePhone: item.consigneePhone,
                        detailAddress: item.detailAddressText
                    })
                } else {
                    this.$api.addOrderAddress({
                        orderId: this.orderInfo.id,
                        consigneeName: item.consigneeName,
                        consigneePhone: item.consigneePhone,
                        detailAddress: item.detailAddressText
                    }).then(res => {
                        if (res.status_code === 1) {
                            this.addressInfo.update = true;
                            this.addressInfo.id = res.data.id;
                        } else {
                            this.$message.error(res.msg)
                        }
                    })
                }
            },
            changeOrderStatus(orderStatus, orderInfo) {
                if (orderStatus === 1) {
                    if (!this.addressInfo.detailAddress) {
                        this.$message.error('请选择收货地址！');
                        return;
                    }
                    
                    this.$confirm('模拟支付宝支付，是否确认支付？', '支付订单', {
                        confirmButtonText: '确认支付',
                        cancelButtonText: '取消',
                        type: 'warning'
                    }).then(() => {
                        this.$api.updateOrder({
                            id: orderInfo.id,
                            orderStatus: orderStatus,
                            paymentStatus: 1,
                            paymentWay: '支付宝',
                        }).then(res => {
                            if (res.status_code === 1) {
                                this.$message({
                                    message: '支付成功！',
                                    type: 'success'
                                });
                                this.orderInfo.orderStatus = orderStatus;
                                this.orderInfo.paymentStatus = 1;
                                this.orderInfo.paymentWay = '支付宝';
                                this.orderInfo.paymentTime = res.data.paymentTime;
                            }
                        })
                    }).catch(() => {});
                } else {
                    let confirmMessage = '';
                    let confirmType = 'warning';
                    
                    switch(orderStatus) {
                        case 2: confirmMessage = '确认发货吗？'; break;
                        case 3: confirmMessage = '确认收到商品了吗？'; confirmType = 'success'; break;
                        case 4: confirmMessage = '确认取消订单吗？'; break;
                    }
                    
                    this.$confirm(confirmMessage, '提示', {
                        confirmButtonText: '确定',
                        cancelButtonText: '取消',
                        type: confirmType
                    }).then(() => {
                        this.$api.updateOrder({
                            id: orderInfo.id,
                            orderStatus: orderStatus,
                        }).then(res => {
                            if (res.status_code === 1) {
                                this.$message({
                                    message: '操作成功！',
                                    type: 'success'
                                });
                                this.orderInfo.orderStatus = orderStatus;
                            }
                        })
                    }).catch(() => {});
                }
            },
            formatTime(timeStr) {
                if (!timeStr) return '';
                return timeStr.substring(0, 10) + ' ' + timeStr.substring(11, 19);
            },
            getStatusTagType(status) {
                const types = ['warning', '', 'primary', 'success', 'info'];
                return types[status] || '';
            }
        }
    }
</script>

<style scoped>
.order-detail-container {
    background-color: #f5f7fa;
    min-height: 100vh;
}

.order-content {
    max-width: 1000px;
    margin: 0 auto;
    padding: 20px;
}

.order-section {
    background-color: #fff;
    border-radius: 4px;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
    margin-bottom: 20px;
    overflow: hidden;
}

.section-header {
    padding: 15px 20px;
    border-bottom: 1px solid #ebeef5;
    display: flex;
    align-items: center;
    justify-content: space-between;
}

.section-title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
}

.clickable:hover {
    cursor: pointer;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

/* 商品信息区域 */
.idle-info-section {
    padding-bottom: 15px;
}

.idle-info-content {
    display: flex;
    padding: 15px 20px;
}

.idle-image {
    width: 120px;
    height: 120px;
    border-radius: 4px;
    flex-shrink: 0;
}

.image-error {
    width: 100%;
    height: 100%;
    display: flex;
    justify-content: center;
    align-items: center;
    background: #f5f7fa;
    color: #c0c4cc;
    font-size: 30px;
}

.idle-text-info {
    margin-left: 20px;
    flex-grow: 1;
}

.idle-name {
    font-size: 18px;
    color: #303133;
    margin: 5px 0 15px;
    line-height: 1.4;
}

.idle-price {
    font-size: 22px;
    color: #f56c6c;
    font-weight: bold;
}

/* 地址信息区域 */
.address-section {
    padding-bottom: 15px;
}

.address-content {
    padding: 15px 20px;
}

.address-person {
    margin-bottom: 8px;
}

.address-person .name {
    font-size: 16px;
    font-weight: 500;
    margin-right: 15px;
}

.address-person .phone {
    font-size: 15px;
    color: #606266;
}

.address-detail {
    font-size: 14px;
    color: #606266;
    line-height: 1.6;
}

.empty-address {
    padding: 30px 20px;
    text-align: center;
    color: #909399;
}

.empty-address i {
    font-size: 20px;
    margin-right: 8px;
    vertical-align: middle;
}

/* 订单信息区域 */
.info-section {
    padding-bottom: 15px;
}

.info-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
    gap: 15px;
    padding: 15px 20px;
}

.info-item {
    font-size: 14px;
    line-height: 1.8;
}

.info-label {
    color: #909399;
    margin-right: 5px;
}

.info-value {
    color: #606266;
}

.info-value.paid {
    color: #67c23a;
    font-weight: 500;
}

/* 操作按钮区域 */
.action-buttons {
    display: flex;
    justify-content: flex-end;
    gap: 15px;
    margin-top: 30px;
}

.action-buttons .el-button {
    padding: 10px 20px;
}

.action-buttons .el-button i {
    margin-right: 5px;
}
</style>