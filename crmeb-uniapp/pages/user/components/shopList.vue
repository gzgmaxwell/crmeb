<template>
  <view>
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
        <view style="text-align: center; flex: 1; line-height: 45px">{{
          compuTotal ? "我卖出的" : "我买到的"
        }}</view>
      </view>
    </view>
    <scroll-view class="list-container" scroll-y @scrolltolower="loadMore">
      <view
        v-for="item in listData"
        :key="item.id"
        style="
          border-bottom: 1px solid #eee;
          margin: 5px 5px;
          background-color: white;
          border-radius: 8px;
        "
      >
        <h3 style="padding: 8px 5px">订单编号: {{ item.orderNo }}</h3>
        <view class="item-content" @click="goDetail(item.productId)">
          <image
            class="item-image"
            :src="item.productImage"
            mode="aspectFill"
          />
          <view class="text">
            <h4>商品名称: {{ item.productName }}</h4>
            <view style="text-align: right; margin: 10px 0px">
              <h4 v-if="compuTotal">共: {{ item.totalCount }} 件商品</h4>
              <h4>实付金额: {{ item.payPrice }}</h4>
            </view>
          </view>
        </view>
        <view style="text-align: right; margin: 10px 5px">
          <button
            v-if="!compuTotal"
            style="margin-right: 10px"
            class="mini-btn"
            type="primary"
            size="mini"
            @click="showEvaluateModal(item)"
          >
            评价
          </button>
          <button
            class="mini-btn"
            type="primary"
            size="mini"
            @click="logistics(item)"
          >
            物流
          </button>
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
import { get_app_plat, app_plat } from "@/utils/enum.js";
import { myOrder, orderReply } from "@/api/myProduct.js";
export default {
  data() {
    return {
      currentPage: 1, // 当前页数
      pageSize: 10, // 每页大小
      loading: false, // 是否正在加载中
      noMore: false, // 是否没有更多数据
      listData: [],
    };
  },
  onLoad() {
    this.getList();
  },
  computed: {
    compuTotal: () => get_app_plat() === app_plat.sell,
  },
  methods: {
    getList() {
      myOrder({ page: this.currentPage, limit: this.pageSize })
        .then((res) => {
          // 数据拼接
          this.listData = [...this.listData, ...res.data.list];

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
    showEvaluateModal(item) {
      uni.showModal({
        title: "评价",
        content: "",
        placeholderText: "请填写您的评价内容",
        editable: true, // 如果需要用户输入，可以设置为 true
        success: (res) => {
          if (res.confirm) {
            if (!res.content) {
              uni.showToast({
                title: "请输入评价内容",
                icon: "error",
              });
              return;
            }
            const prams = {
              comment: res.content,
              orderId: item.orderId,
              productId: item.productId,
            };
            orderReply(prams).then((res) => {
              if (res.code === 200) {
                uni.showToast({
                  title: "评价成功",
                  icon: "success",
                });
              } else {
                uni.showToast({
                  title: "评价失败",
                  icon: "error",
                });
              }
            });
          } else if (res.cancel) {
            return;
          }
        },
      });
    },
    logistics(val) {
      uni.navigateTo({
        url: `./logistics?expressNo=${val.expressNo}&expressName=${val.expressName}`,
      });
    },
    goDetail(productId) {
      uni.navigateTo({
        url: `/pages/goods/goods_details/index?id=${productId}`,
      });
    },
  },
};
</script>

<style lang="scss" scoped>
.list-container {
  height: calc(100vh - 50px); // 根据实际情况调整高度
  overflow-y: auto;
}

.item-content {
  display: flex;
  margin-top: 10px;
}

.text {
  color: #333;
  line-height: 1.5;
  flex: 1;
  margin: 0px 10px;
}

.item-image {
  width: 78px;
  height: 78px;
  border-radius: 8px;
  object-fit: cover; /* 确保图片按比例裁剪 */
  margin: 0px 5px;
}
.message-item {
  margin: 10px 0;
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
  border-radius: 8px 8px 8px 0;
  margin-left: 5px;
}

.message-right {
  background-color: white;
  align-self: flex-end;
  border-radius: 8px 8px 0 8px;
  margin-left: auto;
  margin-right: 5px;
}
uni-modal .uni-modal__textarea {
  border-radius: 5px !important;
  font-size: 14px;
  background-color: whitesmoke;
}
</style>
