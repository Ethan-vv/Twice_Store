<template>
    <div>
        <app-head></app-head>
        <app-body>
            <div class="idle-details-container">
                <!-- 商品信息卡片 -->
                <el-card class="details-card" shadow="hover">
                    <div class="details-header">
                        <div class="details-header-user-info">
                            <el-avatar :size="80" :src="idleItemInfo.user.avatar" fit="cover"></el-avatar>
                            <div class="user-info-text">
                                <div class="details-header-user-info-nickname">{{idleItemInfo.user.nickname}}</div>
                                <div class="details-header-user-info-time">{{idleItemInfo.user.signInTime.substring(0,10)}} 加入平台</div>
                            </div>
                        </div>
                        <div class="details-header-buy" :style="'width:'+(isMaster?'150px;':'280px;')">
                            <div class="price-tag">￥{{idleItemInfo.idlePrice}}</div>
                            <div v-if="!isMaster&&idleItemInfo.idleStatus!==1" class="status-tag off-shelf">闲置已下架或删除</div>
                            <!-- isMaster条件判断达成，不同角色下可操作功能的变化 -->
                            <el-button v-if="!isMaster&&idleItemInfo.idleStatus===1" type="danger" icon="el-icon-goods" @click="buyButton(idleItemInfo)">立即购买</el-button>
                            <el-button v-if="!isMaster&&idleItemInfo.idleStatus===1" :type="isFavorite?'warning':'primary'" plain 
                                :icon="isFavorite?'el-icon-star-on':'el-icon-star-off'" @click="favoriteButton(idleItemInfo)">
                                {{isFavorite?'取消收藏':'收藏'}}
                            </el-button>
                            <el-button v-if="isMaster&&idleItemInfo.idleStatus===1" type="danger" icon="el-icon-remove-outline" @click="changeStatus(idleItemInfo,2)" plain>下架</el-button>
                            <el-button v-if="isMaster&&idleItemInfo.idleStatus===2" type="success" icon="el-icon-circle-plus-outline" @click="changeStatus(idleItemInfo,1)" plain>重新上架</el-button>
                        </div>
                    </div>

                    <el-divider></el-divider>

                    <div class="details-info">
                        <h1 class="details-info-title">{{idleItemInfo.idleName}}</h1>
                        
                        <div class="meta-info">
                            <el-tag type="info" size="small"><i class="el-icon-price-tag"></i> {{formatIdleLabel(idleItemInfo.idleLabel)}}</el-tag>
                            <el-tag type="info" size="small"><i class="el-icon-location-outline"></i> {{idleItemInfo.idlePlace}}</el-tag>
                            <el-tag :type="idleItemInfo.idleStatus===1?'success':'danger'" size="small">
                                <i :class="idleItemInfo.idleStatus===1?'el-icon-shopping-bag-2':'el-icon-lock'"></i> 
                                {{idleItemInfo.idleStatus===1?'出售中':'已下架'}}
                            </el-tag>
                        </div>
                        
                        <div class="details-info-main" v-html="idleItemInfo.idleDetails"></div>
                        
                        <div class="details-picture">
                            <el-image 
                                v-for="(imgUrl,i) in idleItemInfo.pictureList"
                                :key="i"
                                style="width: 100%; margin-bottom: 15px; border-radius: 8px;"
                                :src="imgUrl"
                                :preview-src-list="idleItemInfo.pictureList"
                                fit="cover"
                                lazy>
                                <div slot="placeholder" class="image-slot">
                                    <i class="el-icon-picture-outline"></i>
                                </div>
                            </el-image>
                        </div>
                    </div>
                </el-card>

                <!-- 留言区域卡片 -->
                <el-card class="message-card" shadow="hover">
                    <div class="message-container" id="replyMessageLocation">
                        <h2 class="message-title"><i class="el-icon-chat-line-round"></i> 全部留言</h2>
                        
                        <div class="message-send">
                            <div v-if="isReply" class="reply-indicator">
                                <el-alert 
                                    :title="'回复：'+replyData.toMessage+' @'+replyData.toUserNickname" 
                                    type="info" 
                                    :closable="true"
                                    @close="cancelReply"
                                    close-text="取消回复">
                                </el-alert>
                            </div>
                            <el-input
                                type="textarea"
                                :autosize="{ minRows: 3, maxRows: 6 }"
                                placeholder="留言提问..."
                                v-model="messageContent"
                                maxlength="200"
                                show-word-limit>
                            </el-input>
                            <div class="message-send-button">
                                <el-button type="primary" icon="el-icon-s-promotion" @click="sendMessage" :disabled="!messageContent.trim()">发送留言</el-button>
                            </div>
                        </div>
                        
                        <div class="message-list">
                            <div v-for="(mes,index) in messageList" :key="index" class="message-container-list">
                                <div class="message-container-list-left">
                                    <el-avatar :size="55" :src="mes.fromU.avatar" fit="cover"></el-avatar>
                                    <div class="message-container-list-text">
                                        <div class="message-nickname">
                                            {{mes.fromU.nickname}}
                                            <span v-if="mes.toU.nickname" class="reply-hint">
                                                回复 @{{mes.toU.nickname}}：{{mes.toM.content.substring(0,10)}}{{mes.toM.content.length>10?'...':''}}
                                            </span>
                                        </div>
                                        <div class="message-content" v-html="mes.content"></div>
                                        <div class="message-time">{{mes.createTime}}</div>
                                    </div>
                                </div>
                                <div class="message-container-list-right">
                                    <el-button size="mini" icon="el-icon-chat-round" @click="replyMessage(index)">回复</el-button>
                                </div>
                            </div>
                            
                            <div v-if="messageList.length === 0" class="empty-message">
                                <i class="el-icon-chat-dot-round"></i>
                                <p>暂无留言，快来发表第一条评论吧</p>
                            </div>
                        </div>
                    </div>
                </el-card>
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
        name: "idle-details",
        components: {
            AppHead,
            AppBody,
            AppFoot
        },
        data() {
            return {
                messageContent:'',
                toUser:null,
                toMessage:null,
                isReply:false,
                replyData:{
                    toUserNickname:'',
                    toMessage:''
                },
                messageList:[],
                idleItemInfo:{
                    id:'',
                    idleName:'',
                    idleDetails:'',
                    pictureList:[],
                    idlePrice:0,
                    idlePlace:'',
                    idleLabel:'',
                    idleStatus:-1,
                    userId:'',
                    user:{
                        avatar:'',
                        nickname:'',
                        signInTime:''
                    },
                },
                isMaster:false,
                isFavorite:true,
                favoriteId:0
            };
        },
        created(){
            let id=this.$route.query.id;
            this.$api.getIdleItem({
                id:id
            }).then(res=>{
                console.log(res);
                if(res.data){
                    let list=res.data.idleDetails.split(/\r?\n/);
                    let str='';
                    for(let i=0;i<list.length;i++){
                        str+='<p>'+list[i]+'</p>';
                    }
                    res.data.idleDetails=str;
                    res.data.pictureList=JSON.parse(res.data.pictureList);
                    this.idleItemInfo=res.data;
                    console.log(this.idleItemInfo);
                    let userId=this.getCookie('shUserId');
                    console.log('userid',userId)
                    if(userId == this.idleItemInfo.userId){
                        console.log('isMaster');
                        this.isMaster=true;
                    }
                    this.checkFavorite();
                    this.getAllIdleMessage();
                }
                $('html,body').animate({
                    scrollTop: 0
                }, {duration: 500, easing: "swing"});
            });
        },
        methods: {
            // 格式化分类标签
            formatIdleLabel(label) {
                const labelMap = {
                    '1': '数码',
                    '2': '家电',
                    '3': '户外',
                    '4': '图书',
                    '5': '其他'
                };
                return labelMap[label] || '其他';
            },
            //获取所有留言
            getAllIdleMessage(){
                this.$api.getAllIdleMessage({
                    idleId:this.idleItemInfo.id
                }).then(res=>{
                    console.log('getAllIdleMessage',res.data);
                    if(res.status_code===1){
                        //更新留言列表
                        this.messageList=res.data;
                    }
                }).catch(()=>{
                })
            },
            //检查是否收藏
            checkFavorite(){
                this.$api.checkFavorite({
                    idleId:this.idleItemInfo.id
                }).then(res=>{
                    if(!res.data){
                        this.isFavorite=false;
                    }else {
                        //已收藏，记录收藏ID
                        this.favoriteId=res.data;
                    }
                })
            },
            // 获取cookie值
            getCookie(cname){
                var name = cname + "=";
                var ca = document.cookie.split(';');
                for(var i=0; i<ca.length; i++)
                {
                    var c = ca[i].trim();
                    if (c.indexOf(name)===0) return c.substring(name.length,c.length);
                }
                return "";
            },
            //回复留言
            replyMessage(index){
                //页面滚动到留言输入框位置
                $('html,body').animate({
                    scrollTop: $("#replyMessageLocation").offset().top-600
                }, {duration: 500, easing: "swing"});
                //进入回复状态
                this.isReply=true;
                //更新回复相关数据
                this.replyData.toUserNickname=this.messageList[index].fromU.nickname;
                this.replyData.toMessage=this.messageList[index].content.substring(0,10)+(this.messageList[index].content.length>10?'...':'');
                this.toUser=this.messageList[index].userId;
                this.toMessage=this.messageList[index].id;
            },
            //改变闲置商品状态（上架/下架）--商品主人操作
            changeStatus(idle,status){
                this.$api.updateIdleItem({
                    id:idle.id,
                    idleStatus:status
                }).then(res=>{
                    console.log(res);
                    if(res.status_code===1){
                        this.idleItemInfo.idleStatus=status;
                        this.$message.success(status === 1 ? '商品已重新上架' : '商品已下架');
                    }else {
                        this.$message.error(res.msg)
                    }
                });
            },
            //购买闲置商品
            buyButton(idleItemInfo){
                this.$api.addOrder({
                    idleId:idleItemInfo.id,
                    orderPrice:idleItemInfo.idlePrice,
                }).then(res=>{
                    console.log(res);
                    if(res.status_code===1){
                        //跳转订单页面
                        this.$router.push({path: '/order', query: {id: res.data.id}});
                    }else {
                        this.$message.error(res.msg)
                    }
                }).catch(e=>{

                })
            },
            //收藏或取消收藏闲置商品
            favoriteButton(idleItemInfo){
                if(this.isFavorite){
                    //取消收藏
                    this.$api.deleteFavorite({
                        id: this.favoriteId
                    }).then(res=>{
                        console.log(res);
                        if(res.status_code===1){
                            //已取消收藏
                            this.$message({
                                message: '已取消收藏！',
                                type: 'success'
                            });
                            //更新收藏状态
                            this.isFavorite=false;
                        }else {
                            this.$message.error(res.msg)
                        }
                    }).catch(e=>{
                    })
                }else {
                    //收藏
                    this.$api.addFavorite({
                        idleId:idleItemInfo.id
                    }).then(res=>{
                        console.log(res);
                        if(res.status_code===1){
                            this.$message({
                                message: '已收藏！',
                                type: 'success'
                            });
                            //更新收藏状态和收藏ID
                            this.isFavorite=true;
                            this.favoriteId=res.data;
                        }else {
                            this.$message.error(res.msg)
                        }
                    }).catch(e=>{
                    })
                }
            },
            //取消回复
            cancelReply(){
                this.isReply=false;
                this.toUser=this.idleItemInfo.userId;
                this.toMessage=null;
                this.replyData.toUserNickname='';
                this.replyData.toMessage='';
            },
            //发送留言
            sendMessage(){
                //去除留言内容首位空格
                let content=this.messageContent.trim();
                if(this.toUser==null){
                    this.toUser=this.idleItemInfo.userId;
                }
                if(content){
                    //处理留言内容，添加换行标签
                    let contentList=content.split(/\r?\n/);
                    let contenHtml=contentList[0];
                    for(let i=1;i<contentList.length;i++){
                        contenHtml+='<br>'+contentList[i];
                    }
                    //调用API发送留言
                    this.$api.sendMessage({
                        idleId:this.idleItemInfo.id,
                        content:contenHtml,
                        toUser:this.toUser,
                        toMessage:this.toMessage
                    }).then(res=>{
                        if(res.status_code===1){
                            //显示成功信息
                            this.$message({
                                message: '留言成功！',
                                type: 'success'
                            });
                            //清空留言内容
                            this.messageContent='';
                            //取消回复状态
                            this.cancelReply();
                            //重新获取留言列表
                            this.getAllIdleMessage();
                        }else {
                            this.$message.error("留言失败！"+res.msg);
                        }
                    }).catch(()=>{
                        this.$message.error("留言失败！");
                    });

                }else{
                    this.$message.error("留言为空！");
                }
            }
        },
    }
</script>

<style scoped>
    .idle-details-container {
        min-height: 85vh;
        padding: 20px;
        background-color: #1a1a1a;
        color: #e0e0e0;
    }

    .details-card, .message-card {
        border-radius: 12px;
        margin-bottom: 20px;
        border: 1px solid #3a3a3a;
        background-color: #2d2d2d;
        color: #e0e0e0;
    }

    .details-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 10px 0;
    }

    .details-header-user-info {
        display: flex;
        align-items: center;
    }

    .user-info-text {
        margin-left: 15px;
    }

    .details-header-user-info-nickname {
        font-weight: 600;
        font-size: 18px;
        margin-bottom: 5px;
        color: #e0e0e0;
    }

    .details-header-user-info-time {
        font-size: 14px;
        color: #aaa;
        margin-bottom: 8px;
    }

    .details-header-buy {
        display: flex;
        flex-direction: column;
        align-items: flex-end;
        gap: 12px;
    }

    .price-tag {
        color: #ff6b6b;
        font-size: 28px;
        font-weight: bold;
    }

    .status-tag {
        padding: 6px 12px;
        border-radius: 4px;
        font-size: 14px;
    }

    .off-shelf {
        background-color: #3a2e2e;
        color: #f56c6c;
        border: 1px solid #4d3535;
    }

    .details-info {
        padding: 10px 0;
    }

    .details-info-title {
        font-size: 24px;
        font-weight: 700;
        margin-bottom: 15px;
        color: #e0e0e0;
        line-height: 1.4;
    }

    .meta-info {
        margin-bottom: 20px;
        display: flex;
        gap: 10px;
    }

    .details-info-main {
        font-size: 16px;
        color: #ccc;
        line-height: 1.8;
        margin-bottom: 25px;
    }

    .details-info-main >>> p {
        margin-bottom: 15px;
    }

    .details-picture {
        margin: 25px 0;
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 15px;
    }

    .message-container {
        min-height: 100px;
    }

    .message-title {
        font-size: 20px;
        font-weight: 600;
        margin-bottom: 20px;
        color: #e0e0e0;
        display: flex;
        align-items: center;
        gap: 8px;
    }

    .message-send {
        min-height: 60px;
        margin-bottom: 30px;
    }

    .reply-indicator {
        margin-bottom: 15px;
    }

    .message-send-button {
        margin-top: 15px;
        display: flex;
        justify-content: flex-end;
    }

    .message-list {
        border-top: 1px solid #3a3a3a;
    }

    .message-container-list {
        padding: 20px 0;
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        border-bottom: 1px solid #3a3a3a;
    }

    .message-container-list:last-child {
        border-bottom: none;
    }

    .message-container-list-left {
        display: flex;
        flex: 1;
    }

    .message-container-list-text {
        margin-left: 15px;
        flex: 1;
    }

    .message-nickname {
        font-weight: 600;
        font-size: 16px;
        margin-bottom: 8px;
        color: #e0e0e0;
    }

    .reply-hint {
        font-weight: normal;
        font-size: 14px;
        color: #aaa;
    }

    .message-content {
        font-size: 15px;
        color: #ccc;
        line-height: 1.6;
        margin-bottom: 10px;
    }

    .message-content >>> br {
        content: "";
        display: block;
        margin-bottom: 8px;
    }

    .message-time {
        font-size: 13px;
        color: #909399;
    }

    .empty-message {
        text-align: center;
        padding: 40px 0;
        color: #666;
    }

    .empty-message i {
        font-size: 60px;
        margin-bottom: 15px;
        display: block;
    }

    .empty-message p {
        font-size: 16px;
    }

    /* 深色主题的 Element UI 组件样式 */
    ::v-deep .el-card {
        background-color: #2d2d2d;
        border: 1px solid #3a3a3a;
        color: #e0e0e0;
    }

    ::v-deep .el-card__header {
        border-bottom: 1px solid #3a3a3a;
        background-color: #2d2d2d;
        color: #e0e0e0;
    }

    ::v-deep .el-divider {
        background-color: #3a3a3a;
    }

    ::v-deep .el-tag {
        background-color: #333;
        border-color: #444;
        color: #ccc;
    }

    ::v-deep .el-tag--info {
        background-color: #333;
        border-color: #444;
        color: #aaa;
    }

    ::v-deep .el-tag--success {
        background-color: #2d402d;
        border-color: #3d5a3d;
        color: #67c23a;
    }

    ::v-deep .el-tag--danger {
        background-color: #3a2e2e;
        border-color: #4d3535;
        color: #f56c6c;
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

    ::v-deep .el-alert {
        background-color: #333;
        border: 1px solid #444;
        color: #e0e0e0;
    }

    ::v-deep .el-alert__title {
        color: #e0e0e0;
    }

    ::v-deep .el-alert__closebtn {
        color: #909399;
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

    ::v-deep .el-button--danger {
        background-color: #ff5000;
        border-color: #ff5000;
        color: white;
    }

    ::v-deep .el-button--success {
        background-color: #67c23a;
        border-color: #67c23a;
        color: white;
    }

    ::v-deep .el-button--warning {
        background-color: #e6a23c;
        border-color: #e6a23c;
        color: white;
    }

    ::v-deep .el-button--primary.is-plain {
        background-color: transparent;
        border-color: #409EFF;
        color: #409EFF;
    }

    ::v-deep .el-button--danger.is-plain {
        background-color: transparent;
        border-color: #ff5000;
        color: #ff5000;
    }

    ::v-deep .el-button--success.is-plain {
        background-color: transparent;
        border-color: #67c23a;
        color: #67c23a;
    }

    ::v-deep .el-button--warning.is-plain {
        background-color: transparent;
        border-color: #e6a23c;
        color: #e6a23c;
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
        .idle-details-container {
            padding: 10px;
        }
        
        .details-header {
            flex-direction: column;
            align-items: flex-start;
            gap: 20px;
        }
        
        .details-header-buy {
            align-items: flex-start;
            width: 100% !important;
        }
        
        .details-info {
            padding: 10px 0;
        }
        
        .meta-info {
            flex-wrap: wrap;
        }
        
        .message-container-list {
            flex-direction: column;
        }
        
        .message-container-list-right {
            margin-top: 15px;
            align-self: flex-end;
        }
    }
</style>