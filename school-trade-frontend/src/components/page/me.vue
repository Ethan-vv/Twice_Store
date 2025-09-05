<template>
    <div class="user-center-container">
        <app-head :nickname-value="userInfo.nickname"
                  :avatarValue="userInfo.avatar"></app-head>
        <app-body>
            <div v-show="!eidtAddress">
                <!-- 用户信息卡片 -->
                <div class="user-info-container">
                    <div class="user-info-card">
                        <el-upload
                                action="http://localhost:8080/file/"
                                :on-success="fileHandleSuccess"
                                :file-list="imgFileList"
                                accept="image/*"
                        >
                            <el-image
                                    class="user-avatar"
                                    :src="userInfo.avatar"
                                    fit="cover"></el-image>
                        </el-upload>
                        <div class="user-info-content">
                            <h2 class="user-nickname">{{userInfo.nickname}}</h2>
                            <p class="user-join-time">加入时间: {{userInfo.signInTime}}</p>
                            <div class="user-actions">
                                <el-button type="primary" icon="el-icon-edit" @click="userInfoDialogVisible = true">编辑资料</el-button>
                                <el-button type="primary" plain icon="el-icon-location-outline" @click="eidtAddress=true">管理地址</el-button>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- 个人信息编辑对话框 -->
                <el-dialog
                        @close="finishEdit"
                        title="编辑个人信息"
                        :visible.sync="userInfoDialogVisible"
                        width="450px">
                    <div class="edit-form">
                        <div class="edit-tip">昵称</div>
                        <el-input
                                v-model="userInfo.nickname"
                                :disabled="notUserNicknameEdit"
                                @change="saveUserNickname">
                            <el-button slot="append" type="warning" icon="el-icon-edit"
                                       @click="notUserNicknameEdit = false">编辑
                            </el-button>
                        </el-input>

                        <div v-if="userPasswordEdit">
                            <div class="edit-tip">原密码</div>
                            <el-input v-model="userPassword1" show-password></el-input>
                            <div class="edit-tip">新密码</div>
                            <el-input v-model="userPassword2" show-password></el-input>
                            <div class="edit-tip">确认新密码</div>
                            <el-input v-model="userPassword3" show-password></el-input>
                            <div class="edit-tip"></div>
                            <el-button type="primary" @click="savePassword" plain>确认修改</el-button>
                        </div>
                        <div v-else>
                            <div class="edit-tip">密码</div>
                            <el-input
                                    value="123456"
                                    :disabled="true"
                                    show-password>
                                <el-button slot="append" type="warning" icon="el-icon-edit"
                                           @click="userPasswordEdit = true">编辑
                                </el-button>
                            </el-input>
                        </div>
                    </div>
                    <span slot="footer" class="dialog-footer">
                        <el-button @click="userInfoDialogVisible=false">完成</el-button>
                    </span>
                </el-dialog>

                <!-- 商品列表区域 -->
                <div class="idle-container">
                    <el-tabs v-model="activeName" class="idle-tabs">
                        <el-tab-pane label="我发布的" name="1"></el-tab-pane>
                        <el-tab-pane label="我下架的" name="2"></el-tab-pane>
                        <el-tab-pane label="我收藏的" name="3"></el-tab-pane>
                        <el-tab-pane label="我卖出的" name="4"></el-tab-pane>
                        <el-tab-pane label="我买到的" name="5"></el-tab-pane>
                    </el-tabs>
                    
                    <div class="idle-list">
                        <div v-for="(item,index) in dataList[activeName-1]" class="idle-item">
                            <div class="idle-item-content" @click="toDetails(activeName,item)">
                                <el-image class="idle-image" :src="item.imgUrl" fit="cover">
                                    <div slot="error" class="image-slot">
                                        <i class="el-icon-picture-outline"></i>
                                    </div>
                                </el-image>
                                <div class="idle-info">
                                    <h3 class="idle-title">{{item.idleName}}</h3>
                                    <p class="idle-desc" v-html="item.idleDetails"></p>
                                    <div class="idle-meta">
                                        <span class="idle-time">{{item.timeStr}}</span>
                                        <span class="idle-price">￥{{item.idlePrice}}</span>
                                        <span v-if="(activeName==='4'||activeName==='5')" class="order-status">{{orderStatus[item.orderStatus]}}</span>
                                    </div>
                                </div>
                                <div class="idle-actions" v-if="activeName!=='4'&&activeName!=='5'">
                                    <el-button type="danger" size="mini" plain @click.stop="handle(activeName,item,index)">
                                        {{handleName[activeName-1]}}
                                    </el-button>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- 地址管理区域 -->
            <div v-show="eidtAddress" class="address-container">
                <el-page-header class="address-header" @back="eidtAddress=false" content="收货地址管理"></el-page-header>
                
                <div class="address-form-container">
                    <h3 class="form-title">新增收货地址</h3>
                    <el-form class="address-form" label-position="top">
                        <el-form-item label="收货人姓名">
                            <el-input v-model="addressInfo.consigneeName" maxlength="10" show-word-limit></el-input>
                        </el-form-item>
                        <el-form-item label="手机号">
                            <el-input v-model="addressInfo.consigneePhone" maxlength="11" show-word-limit></el-input>
                        </el-form-item>
                        <el-form-item label="省/市/区">
                            <el-cascader
                                :options="options"
                                v-model="selectedOptions"
                                @change="handleAddressChange"
                                :separator="' '"
                            ></el-cascader>
                        </el-form-item>
                        <el-form-item label="详细地址">
                            <el-input 
                                v-model="addressInfo.detailAddress"
                                maxlength="50" 
                                show-word-limit
                                placeholder="请输入详细地址（如道路、门牌号、小区、楼栋号等信息）">
                            </el-input>
                        </el-form-item>
                        <el-form-item>
                            <el-checkbox v-model="addressInfo.defaultFlag">设为默认地址</el-checkbox>
                            <el-button type="primary" @click="saveAddress">保存地址</el-button>
                        </el-form-item>
                    </el-form>
                </div>
                
                <div class="address-list-container">
                    <h3 class="list-title">我的收货地址</h3>
                    <el-table class="address-table" :data="addressData" stripe>
                        <el-table-column
                                prop="consigneeName"
                                label="收货人姓名"
                                width="100">
                        </el-table-column>
                        <el-table-column
                                prop="consigneePhone"
                                label="手机号"
                                width="120">
                        </el-table-column>
                        <el-table-column
                                prop="detailAddressText"
                                label="地址"
                                width="270">
                        </el-table-column>
                        <el-table-column label="操作">
                            <template slot-scope="scope">
                                <el-button
                                        size="mini"
                                        @click="handleEdit(scope.$index, scope.row)">编辑
                                </el-button>
                                <el-button
                                        size="mini"
                                        type="danger"
                                        @click="handleDelete(scope.$index, scope.row)">删除
                                </el-button>
                            </template>
                        </el-table-column>
                        <el-table-column label="是否默认地址" width="110">
                            <template slot-scope="scope">
                                <el-button v-if="!scope.row.defaultFlag"
                                           size="mini"
                                           @click="handleSetDefault(scope.$index, scope.row)">设为默认
                                </el-button>
                                <div v-else style="padding-left: 10px;color: #409EFF;">{{scope.row.defaultAddress}}
                                </div>
                            </template>
                        </el-table-column>
                    </el-table>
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
    import options from '../common/country-data.js'

    export default {
        name: "me",
        components: {
            AppHead,
            AppBody,
            AppFoot
        },
        data() {
            return {
                imgFileList: [],
                addressInfo: {
                    consigneeName: '',
                    consigneePhone: '',
                    provinceName: '',
                    cityName: '',
                    regionName: '',
                    detailAddress: '',
                    defaultFlag: false
                },
                activeName: '1',
                handleName: ['下架', '删除', '取消收藏', '', ''],
                dataList: [
                    [],
                    [],
                    [],
                    [],
                    [],
                    [],
                    [],
                    [],
                ],
                orderStatus: ['待付款', '待发货', '待收货', '已完成', '已取消'],
                userInfoDialogVisible: false,
                notUserNicknameEdit: true,
                userPasswordEdit: false,
                userPassword1: '',
                userPassword2: '',
                userPassword3: '',
                eidtAddress: false,
                selectedOptions: [],//存放默认值
                options: options,   //存放城市数据,
                userInfo: {
                    accountNumber: "",
                    avatar: "",
                    nickname: "",
                    signInTime: "",
                },
                addressData: []
            };
        },
        created() {
            if (!this.$globalData.userInfo.nickname) {
                this.$api.getUserInfo().then(res => {
                    if (res.status_code === 1) {
                        res.data.signInTime = res.data.signInTime.substring(0, 10);
                        console.log(res.data);
                        this.$globalData.userInfo = res.data;
                        this.userInfo = this.$globalData.userInfo;
                    }
                })
            } else {
                this.userInfo = this.$globalData.userInfo;
                console.log(this.userInfo);
            }
            this.getAddressData();
            this.getIdleItemData();
            this.getMyOrder();
            this.getMySoldIdle();
            this.getMyFavorite();
        },
        methods: {
            getMyFavorite(){
                this.$api.getMyFavorite().then(res=>{
                    console.log('getMyFavorite',res);
                    if (res.status_code === 1){
                        for (let i = 0; i < res.data.length; i++) {
                            let pictureList = JSON.parse(res.data[i].idleItem.pictureList);
                            this.dataList[2].push({
                                favoriteId:res.data[i].id,
                                id:res.data[i].idleItem.id,
                                imgUrl:pictureList.length > 0 ? pictureList[0] : '',
                                idleName:res.data[i].idleItem.idleName,
                                idleDetails:res.data[i].idleItem.idleDetails,
                                timeStr:res.data[i].createTime.substring(0, 10) + " " + res.data[i].createTime.substring(11, 19),
                                idlePrice:res.data[i].idleItem.idlePrice
                            });
                        }
                    }
                })
            },
            getMySoldIdle(){
                this.$api.getMySoldIdle().then(res=>{
                    if (res.status_code === 1){
                        console.log('getMySoldIdle',res.data);
                        for (let i = 0; i < res.data.length; i++) {
                            let pictureList = JSON.parse(res.data[i].idleItem.pictureList);
                            this.dataList[3].push({
                                id:res.data[i].id,
                                imgUrl:pictureList.length > 0 ? pictureList[0] : '',
                                idleName:res.data[i].idleItem.idleName,
                                idleDetails:res.data[i].idleItem.idleDetails,
                                timeStr:res.data[i].createTime.substring(0, 10) + " " + res.data[i].createTime.substring(11, 19),
                                idlePrice:res.data[i].orderPrice,
                                orderStatus:res.data[i].orderStatus
                            });
                        }
                    }
                })
            },
            getMyOrder(){
                this.$api.getMyOrder().then(res=>{
                    if (res.status_code === 1){
                        console.log('getMyOrder',res.data);
                        for (let i = 0; i < res.data.length; i++) {
                            let pictureList = JSON.parse(res.data[i].idleItem.pictureList);
                            this.dataList[4].push({
                                id:res.data[i].id,
                                imgUrl:pictureList.length > 0 ? pictureList[0] : '',
                                idleName:res.data[i].idleItem.idleName,
                                idleDetails:res.data[i].idleItem.idleDetails,
                                timeStr:res.data[i].createTime.substring(0, 10) + " " + res.data[i].createTime.substring(11, 19),
                                idlePrice:res.data[i].orderPrice,
                                orderStatus:res.data[i].orderStatus
                            });
                        }
                    }
                })
            },
            getIdleItemData() {
                this.$api.getAllIdleItem().then(res => {
                    console.log(res);
                    if (res.status_code === 1) {
                        for (let i = 0; i < res.data.length; i++) {
                            res.data[i].timeStr = res.data[i].releaseTime.substring(0, 10) + " " + res.data[i].releaseTime.substring(11, 19);
                            let pictureList = JSON.parse(res.data[i].pictureList);
                            res.data[i].imgUrl = pictureList.length > 0 ? pictureList[0] : '';
                            if (res.data[i].idleStatus === 1) {
                                this.dataList[0].push(res.data[i]);
                            } else if (res.data[i].idleStatus === 2) {
                                this.dataList[1].push(res.data[i]);
                            }
                        }
                    }
                })
            },
            getAddressData() {
                this.$api.getAddress().then(res => {
                    if (res.status_code === 1) {
                        let data = res.data;
                        for (let i = 0; i < data.length; i++) {
                            data[i].detailAddressText = data[i].provinceName + data[i].cityName + data[i].regionName + data[i].detailAddress;
                            data[i].defaultAddress = data[i].defaultFlag ? '默认地址' : '设为默认';
                        }
                        console.log(data);
                        this.addressData = data;
                    }
                })
            },
            handleClick(tab, event) {
                console.log(this.activeName);
            },
            saveUserNickname() {
                this.notUserNicknameEdit = true;
                this.$api.updateUserPublicInfo({
                    nickname: this.userInfo.nickname
                }).then(res => {
                    console.log(res);
                    this.$globalData.userInfo.nickname = this.userInfo.nickname;
                })

            },
            savePassword() {
                if (!this.userPassword1 || !this.userPassword2) {
                    this.$message.error('密码为空！');
                } else if (this.userPassword2 === this.userPassword3) {
                    this.$api.updatePassword({
                        oldPassword: this.userPassword1,
                        newPassword: this.userPassword2
                    }).then(res => {
                        if (res.status_code === 1) {
                            this.userPasswordEdit = false;
                            this.$message({
                                message: '修改成功！',
                                type: 'success'
                            });
                            this.userPassword1 = '';
                            this.userPassword2 = '';
                            this.userPassword3 = '';
                        } else {
                            this.$message.error('旧密码错误，修改失败！');
                        }
                    })
                } else {
                    this.$message.error('两次输入的密码不一致！');
                }

            },
            finishEdit() {
                this.notUserNicknameEdit = true;
                this.userInfoDialogVisible = false;
                this.userPasswordEdit = false;
            },
            handleAddressChange(value) {
                console.log(value);
                this.addressInfo.provinceName = value[0];
                this.addressInfo.cityName = value[1];
                this.addressInfo.regionName = value[2];
            },
            handleEdit(index, row) {
                console.log(index, row);
                this.addressInfo = JSON.parse(JSON.stringify(row));
                this.selectedOptions = ['', '', ''];
                this.selectedOptions[0] = row.provinceName;
                this.selectedOptions[1] = row.cityName;
                this.selectedOptions[2] = row.regionName;
            },
            handleDelete(index, row) {
                console.log(index, row);
                this.$confirm('是否确定删除该地址?', '提示', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    type: 'warning'
                }).then(() => {
                    this.$api.deleteAddress(row).then(res => {
                        if (res.status_code === 1) {
                            this.$message({
                                message: '删除成功！',
                                type: 'success'
                            });
                            this.addressData.splice(index, 1);
                            if (row.defaultFlag && this.addressData.length > 0) {
                                this.addressData[0].defaultFlag = true;
                                this.addressData[0].defaultAddress = '默认地址';
                                this.update({
                                    id: this.addressData[0].id,
                                    defaultFlag: true
                                });
                            }
                        } else {
                            this.$message.error('系统异常，删除失败！')
                        }
                    }).catch(() => {
                        this.$message.error('网络异常！')
                    });
                }).catch(() => {
                });

            },
            handleSetDefault(index, row) {
                console.log(index, row);
                row.defaultFlag = true;
                this.update(row);
            },
            toDetails(activeName, item) {
                if (activeName === '4'||activeName === '5') {
                    this.$router.push({path: '/order', query: {id: item.id}});
                } else {
                    this.$router.push({path: '/details', query: {id: item.id}});
                }
            },
            handle(activeName,item,index) {
                console.log(activeName,item,index);
                this.$confirm('是否确认？', '提示', {
                    confirmButtonText: '确认',
                    cancelButtonText: '取消',
                    type: 'warning'
                }).then(() => {
                    if(activeName==='1'){
                        this.$api.updateIdleItem({
                            id:item.id,
                            idleStatus:2
                        }).then(res=>{
                            console.log(res);
                            if(res.status_code===1){
                                this.dataList[0].splice(index,1);
                                item.idleStatus=2;
                                this.dataList[1].unshift(item);
                            }else {
                                this.$message.error(res.msg)
                            }
                        });
                    }else if(activeName==='2'){
                        this.$api.updateIdleItem({
                            id:item.id,
                            idleStatus:0
                        }).then(res=>{
                            console.log(res);
                            if(res.status_code===1){
                                this.dataList[1].splice(index,1);
                            }else {
                                this.$message.error(res.msg)
                            }
                        });
                    }else if(activeName==='3'){
                        this.$api.deleteFavorite({
                            id: item.favoriteId
                        }).then(res=>{
                            console.log(res);
                            if(res.status_code===1){
                                this.$message({
                                    message: '已取消收藏！',
                                    type: 'success'
                                });
                                this.dataList[2].splice(index,1);
                            }else {
                                this.$message.error(res.msg)
                            }
                        }).catch(e=>{
                        })
                    }
                }).catch(() => {
                });

            },
            fileHandleSuccess(response, file, fileList) {
                console.log("file:", response, file, fileList);
                let imgUrl = response.data;
                this.imgFileList = [];
                this.$api.updateUserPublicInfo({
                    avatar: imgUrl
                }).then(res => {
                    console.log(res);
                    this.userInfo.avatar = imgUrl;
                    this.$globalData.userInfo.avatar = imgUrl;
                })
            },
            update(data) {
                this.$api.updateAddress(data).then(res => {
                    if (res.status_code === 1) {
                        this.getAddressData();
                        this.$message({
                            message: '修改成功！',
                            type: 'success'
                        });
                    } else {
                        this.$message.error('系统异常，修改失败！')
                    }
                }).catch(() => {
                    this.$message.error('网络异常！')
                })
            },
            saveAddress() {
                if (this.addressInfo.id) {
                    console.log('update:', this.addressInfo);
                    this.update(this.addressInfo);
                    this.addressInfo = {
                        consigneeName: '',
                        consigneePhone: '',
                        provinceName: '',
                        cityName: '',
                        regionName: '',
                        detailAddress: '',
                        defaultFlag: false
                    };
                    this.selectedOptions = [];
                } else {
                    if (this.addressData.length >= 5) {
                        this.$message.error('已达到最大地址数量！')
                    } else {
                        console.log(this.addressInfo);
                        this.$api.addAddress(this.addressInfo).then(res => {
                            if (res.status_code === 1) {
                                this.getAddressData();
                                this.$message({
                                    message: '新增成功！',
                                    type: 'success'
                                });
                                this.selectedOptions = [];
                                this.addressInfo = {
                                    consigneeName: '',
                                    consigneePhone: '',
                                    provinceName: '',
                                    cityName: '',
                                    regionName: '',
                                    detailAddress: '',
                                    defaultFlag: false
                                };
                            } else {
                                this.$message.error('系统异常，新增失败！')
                            }
                        }).catch(e => {
                            this.$message.error('网络异常！')
                        })
                    }
                }
            }
        }
    }
</script>

<style scoped>
.user-center-container {
    background-color: #1a1a1a;
    min-height: 100vh;
    color: #e0e0e0;
}

/* 用户信息卡片 */
.user-info-container {
    padding: 20px;
}

.user-info-card {
    display: flex;
    align-items: center;
    background: #2d2d2d;
    border-radius: 12px;
    padding: 24px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
    margin: 20px;
    border: 1px solid #3a3a3a;
}

.user-avatar {
    width: 120px;
    height: 120px;
    border-radius: 50%;
    border: 3px solid #3a3a3a;
    transition: all 0.3s;
}

.user-avatar:hover {
    transform: scale(1.05);
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.3);
}

.user-info-content {
    margin-left: 30px;
    flex: 1;
}

.user-nickname {
    font-size: 24px;
    font-weight: 600;
    margin: 0 0 8px;
    color: #e0e0e0;
}

.user-join-time {
    font-size: 14px;
    color: #aaa;
    margin: 0 0 16px;
}

.user-actions {
    display: flex;
    gap: 12px;
}

/* 编辑表单 */
.edit-form {
    padding: 0 20px;
}

.edit-tip {
    font-size: 14px;
    margin: 15px 0 5px;
    color: #bbb;
}

/* 商品列表 */
.idle-container {
    background: #2d2d2d;
    border-radius: 12px;
    padding: 20px;
    margin: 20px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
    border: 1px solid #3a3a3a;
}

.idle-tabs {
    margin-bottom: 20px;
}

.idle-list {
    display: grid;
    gap: 16px;
}

.idle-item {
    border-radius: 8px;
    overflow: hidden;
    transition: all 0.3s;
}

.idle-item:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.3);
}

.idle-item-content {
    display: flex;
    padding: 16px;
    background: #333;
    border-radius: 8px;
}

.idle-image {
    width: 100px;
    height: 100px;
    border-radius: 6px;
    object-fit: cover;
}

.idle-info {
    flex: 1;
    margin-left: 16px;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
}

.idle-title {
    font-size: 16px;
    font-weight: 600;
    margin: 0 0 8px;
    color: #e0e0e0;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}

.idle-desc {
    font-size: 14px;
    color: #ccc;
    margin: 0 0 8px;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
}

.idle-meta {
    display: flex;
    align-items: center;
    justify-content: space-between;
}

.idle-time {
    font-size: 12px;
    color: #999;
}

.idle-price {
    font-size: 16px;
    font-weight: 600;
    color: #ff6b6b;
}

.order-status {
    font-size: 12px;
    padding: 2px 8px;
    border-radius: 4px;
    background: #3a3a3a;
    color: #ccc;
}

.idle-actions {
    display: flex;
    align-items: center;
    margin-left: 16px;
}

/* 地址管理 */
.address-container {
    background: #2d2d2d;
    border-radius: 12px;
    padding: 24px;
    margin: 20px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
    border: 1px solid #3a3a3a;
    color: #e0e0e0;
}

.address-header {
    margin-bottom: 24px;
}

.address-form-container {
    background: #333;
    border-radius: 8px;
    padding: 24px;
    margin-bottom: 24px;
    border: 1px solid #3a3a3a;
}

.form-title {
    font-size: 18px;
    font-weight: 600;
    margin: 0 0 16px;
    color: #e0e0e0;
}

.address-form {
    max-width: 600px;
}

.address-list-container {
    background: #333;
    border-radius: 8px;
    padding: 24px;
    border: 1px solid #3a3a3a;
}

.list-title {
    font-size: 18px;
    font-weight: 600;
    margin: 0 0 16px;
    color: #e0e0e0;
}

.address-table {
    width: 100%;
    border-radius: 8px;
    overflow: hidden;
}

/* 深色主题的 Element UI 组件样式 */
::v-deep .el-upload {
    border: none;
}

::v-deep .el-dialog {
    background-color: #2d2d2d;
    border: 1px solid #3a3a3a;
}

::v-deep .el-dialog__title {
    color: #e0e0e0;
}

::v-deep .el-dialog__header {
    border-bottom: 1px solid #3a3a3a;
}

::v-deep .el-dialog__headerbtn .el-dialog__close {
    color: #909399;
}

::v-deep .el-dialog__headerbtn .el-dialog__close:hover {
    color: #409EFF;
}

::v-deep .el-dialog__body {
    color: #e0e0e0;
    padding: 20px;
}

::v-deep .el-dialog__footer {
    border-top: 1px solid #3a3a3a;
}

::v-deep .el-input__inner {
    background-color: #3a3a3a;
    border: 1px solid #444;
    color: #e0e0e0;
}

::v-deep .el-input__inner:focus {
    border-color: #409EFF;
}

::v-deep .el-textarea__inner {
    background-color: #3a3a3a;
    border: 1px solid #444;
    color: #e0e0e0;
}

::v-deep .el-textarea__inner:focus {
    border-color: #409EFF;
}

::v-deep .el-input__count {
    color: #aaa;
    background: transparent;
}

::v-deep .el-button {
    background-color: #333;
    border: 1px solid #444;
    color: #e0e0e0;
}

::v-deep .el-button--primary {
    background-color: #409EFF;
    border-color: #409EFF;
    color: white;
}

::v-deep .el-button--primary:hover {
    background-color: #66b1ff;
    border-color: #66b1ff;
}

::v-deep .el-button--danger {
    background-color: #ff5000;
    border-color: #ff5000;
    color: white;
}

::v-deep .el-button--danger:hover {
    background-color: #ff6633;
    border-color: #ff6633;
}

::v-deep .el-button--warning {
    background-color: #e6a23c;
    border-color: #e6a23c;
    color: white;
}

::v-deep .el-button--warning:hover {
    background-color: #ebb563;
    border-color: #ebb563;
}

::v-deep .el-button--primary.is-plain {
    background-color: transparent;
    border-color: #409EFF;
    color: #409EFF;
}

::v-deep .el-button--primary.is-plain:hover {
    background-color: #409EFF;
    color: white;
}

::v-deep .el-button--danger.is-plain {
    background-color: transparent;
    border-color: #ff5000;
    color: #ff5000;
}

::v-deep .el-button--danger.is-plain:hover {
    background-color: #ff5000;
    color: white;
}

::v-deep .el-tabs__nav-wrap::after {
    display: none;
}

::v-deep .el-tabs--card>.el-tabs__header {
    border-bottom: 1px solid #3a3a3a;
    background-color: #2d2d2d;
}

::v-deep .el-tabs--card>.el-tabs__header .el-tabs__nav {
    border: 1px solid #3a3a3a;
}

::v-deep .el-tabs--card>.el-tabs__header .el-tabs__item {
    border-right: 1px solid #3a3a3a;
    background-color: #2d2d2d;
    color: #ccc;
}

::v-deep .el-tabs--card>.el-tabs__header .el-tabs__item.is-active {
    background-color: #3a3a3a;
    color: #409EFF;
    border-bottom-color: #3a3a3a;
}

::v-deep .el-tabs__active-bar {
    background-color: #409EFF;
}

::v-deep .el-table {
    background-color: #333;
    color: #e0e0e0;
}

::v-deep .el-table th {
    background-color: #3a3a3a;
    color: #e0e0e0;
}

::v-deep .el-table td {
    background-color: #333;
    color: #e0e0e0;
}

::v-deep .el-table tr {
    background-color: #333;
}

::v-deep .el-table--striped .el-table__body tr.el-table__row--striped td {
    background-color: #3a3a3a;
}

::v-deep .el-table__body tr:hover > td {
    background-color: #444;
}

::v-deep .el-table__border {
    border: 1px solid #444;
}

::v-deep .el-table__header-wrapper {
    border-bottom: 1px solid #444;
}

::v-deep .el-checkbox__input.is-checked .el-checkbox__inner {
    background-color: #409EFF;
    border-color: #409EFF;
}

::v-deep .el-checkbox__input.is-checked + .el-checkbox__label {
    color: #409EFF;
}

::v-deep .el-checkbox__inner {
    background-color: #3a3a3a;
    border: 1px solid #444;
}

::v-deep .el-checkbox__inner:hover {
    border-color: #409EFF;
}

::v-deep .el-checkbox__label {
    color: #e0e0e0;
}

::v-deep .el-cascader .el-input .el-input__inner {
    background-color: #3a3a3a;
    border: 1px solid #444;
    color: #e0e0e0;
}

::v-deep .el-page-header {
    color: #e0e0e0;
}

::v-deep .el-page-header__content {
    color: #e0e0e0;
}

::v-deep .el-page-header__title {
    color: #909399;
}

::v-deep .el-image {
    background-color: #222;
}

::v-deep .el-image__placeholder {
    background-color: #222;
}

::v-deep .el-image__error {
    background-color: #222;
    color: #909399;
}

/* 响应式设计 */
@media (max-width: 768px) {
    .user-info-card {
        flex-direction: column;
        text-align: center;
        padding: 20px;
    }
    
    .user-info-content {
        margin-left: 0;
        margin-top: 16px;
    }
    
    .user-actions {
        flex-direction: column;
    }
    
    .idle-item-content {
        flex-direction: column;
    }
    
    .idle-info {
        margin-left: 0;
        margin-top: 12px;
    }
    
    .idle-meta {
        flex-direction: column;
        align-items: flex-start;
        gap: 8px;
    }
    
    .address-form-container,
    .address-list-container {
        padding: 16px;
    }
    
    .form-title,
    .list-title {
        font-size: 16px;
    }
}
</style>