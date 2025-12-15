<template>
  <view class="container">
    <view style="text-align: center; font-size: 18px; margin: 10px 0px"
      >消息</view
    >
    <scroll-view class="list-container" scroll-y @scrolltolower="loadMore">
      <view class="list-item" v-for="item in listData" :key="item.orderId">
        <view class="item-content line1" @click="msgFn(item)">
          <h3 class="item-text line1">商品名称: {{ item.productName }}</h3>
          <h5 class="item-text line1">订单编号: {{ item.orderNo }}</h5>
          <h4 class="item-text line1">{{ item.lastMessage }}</h4>
        </view>
        <image class="item-image" :src="item.productImage" mode="aspectFill" />
      </view>
      <!-- 加载提示 -->
      <view v-if="loading" style="text-align: center; padding: 10px"
        >加载中...</view
      >
      <view v-if="noMore" style="text-align: center; padding: 10px"
        >没有更多数据了</view
      >
    </scroll-view>
    <pageFooter></pageFooter>
  </view>
</template>

<script>
import { orderPage } from "@/api/messageInfo.js";
import pageFooter from "@/components/pageFooter/index.vue";

export default {
  components: {
    pageFooter,
  },
  data() {
    return {
      listData: [],
      currentPage: 1, // 当前页数
      pageSize: 10, // 每页大小
      loading: false, // 是否正在加载中
      noMore: false, // 是否没有更多数据
    };
  },
  onLoad() {
    this.getList(); // 初始加载第一页数据
  },

  methods: {
    // 获取分页数据
    getList() {
      if (this.loading || this.noMore) return; // 避免重复加载
      this.loading = true;

      orderPage({ page: this.currentPage, limit: this.pageSize })
        .then((res) => {
          const newData = res.data.list.map((item) => {
            // 如果 productQaasList 为空，返回空字符串
            if (!item.productQaasList || item.productQaasList.length === 0) {
              return { ...item, lastMessage: "" };
            }
            // 获取最后一项，并根据逻辑返回值
            const lastItem =
              item.productQaasList[item.productQaasList.length - 1];
            const lastMessage = lastItem.answer || lastItem.question || "";
            return { ...item, lastMessage };
          });

          // 数据拼接
          this.listData = [...this.listData, ...newData];

          // 判断是否还有更多数据
          if (newData.length < this.pageSize) {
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

    // 点击消息处理逻辑
    msgFn(val) {
      uni.navigateTo({
        url: `./components/info?data=${encodeURIComponent(
          JSON.stringify(val)
        )}`,
      });
    },
  },
};
</script>
<style lang="scss">
.list-container {
  // padding: 16px;
  background-color: #f9f9f9;
  height: calc(95vh - 60px); // 根据实际情况调整高度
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
</style>
