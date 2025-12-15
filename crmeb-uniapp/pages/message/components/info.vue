<template>
  <view class="container">
    <view style="width: 100%; height: 45px">
      <view
        style="
          display: flex;
          align-items: center;
          justify-content: space-between;
          padding: 0 10px;
        "
      >
        <view
          style="line-height: 45px"
          class="iconfont icon-xiangzuo"
          @click="goback()"
        ></view>
        <view style="text-align: center; flex: 1; line-height: 45px">对话</view>
      </view>
    </view>
    <view class="list-item" @click="goDetail">
      <view class="item-content line1">
        <h2 class="item-text line1">商品名称: {{ productName }}</h2>
        <h3 class="item-text line1">订单编号: {{ orderNo }}</h3>
      </view>
      <image class="item-image" :src="productImage" mode="aspectFill" />
    </view>

    <scroll-view class="list-container" scroll-y @scrolltolower="loadMore">
      <view v-for="(item, index) in chatData" :key="index" class="message-item">
        <view v-if="item.question" class="message message-left">
          {{ item.question }}
        </view>
        <view v-if="item.answer" class="message message-right">
          {{ item.answer }}
        </view>
      </view>
      <!-- 加载提示 -->
      <view v-if="loading" style="text-align: center; padding: 10px"
        >加载中...</view
      >
      <view v-if="noMore" style="text-align: center; padding: 10px"
        >没有更多数据了</view
      >
    </scroll-view>
  </view>
</template>

<script>
import { orderQaas } from "@/api/messageInfo.js";
export default {
  data() {
    return {
      currentPage: 1, // 当前页数
      pageSize: 10, // 每页大小
      loading: false, // 是否正在加载中
      noMore: false, // 是否没有更多数据
      orderId: "",
      productName: "",
      orderNo: "",
      productImage: "",
      productId: "",
      chatData: [],
    };
  },
  onLoad(val) {
    const data = JSON.parse(decodeURIComponent(val.data));
    this.productName = data.productName;
    this.orderNo = data.orderNo;
    this.productImage = data.productImage;
    this.orderId = data.orderId;
    this.productId = data.productId;
    this.getList(); // 初始加载第一页数据
  },
  methods: {
    getList() {
      // 获取分页数据
      if (this.loading || this.noMore) return; // 避免重复加载
      this.loading = true;
      const prams = {
        page: this.currentPage,
        limit: this.pageSize,
        id: this.orderId,
      };
      orderQaas(prams)
        .then((res) => {
          // 数据拼接
          this.chatData = [...this.chatData, ...res.data.list];

          // 判断是否还有更多数据
          if (res.data.list.length < this.pageSize) {
            this.noMore = true;
          }
          this.loading = false;
        })
        .catch(() => {
          this.loading = false;
        });
    },
    // 滚动触底事件
    loadMore() {
      if (this.noMore) return; // 如果没有更多数据，不再加载
      this.currentPage += 1; // 页数加1
      this.getList(); // 加载下一页数据
    },
    goback() {
      return history.back();
    },
    // 跳转详情
    goDetail() {
      uni.navigateTo({
        url: `/pages/goods/goods_details/index?id=${this.productId}`,
      });
    },
  },
};
</script>

<style lang="scss" scoped>
.list-container {
  height: 75vh;
  overflow-y: auto;
}

.list-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  border-bottom: 1px solid #eee;
  background-color: white;
  margin: 5px;
  border-radius: 5px;
}

.item-content {
  flex: 1;
  margin-right: 12px; /* 图片和文字间的间距 */
}

.item-text {
  color: #333;
  padding: 5px 0px;
  font-size: 14px; /* 调整文字大小 */
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap; /* 单行显示 */
}

.item-image {
  width: 78px;
  height: 78px;
  border-radius: 8px;
  object-fit: cover; /* 确保图片按比例裁剪 */
}
.message-item {
  // margin: 10px 0;
}

.message {
  max-width: 70%;
  padding: 10px;
  border-radius: 8px;
  line-height: 1.5;
}

.message-left {
  background-color: white;
  align-self: flex-start;
  text-align: left;
  border-radius: 8px;
  margin: 10px 0px 10px 5px;
}

.message-right {
  background-color: white;
  align-self: flex-end;
  border-radius: 8px;
  margin-left: auto;
  margin-right: 5px;
  margin-top: 10px;
  margin-bottom: 10px;
}
</style>
