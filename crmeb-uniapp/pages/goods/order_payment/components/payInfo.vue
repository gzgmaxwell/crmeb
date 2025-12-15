<template>
  <view class="container">
    <view
      style="
        text-align: center;
        font-size: 18px;
        margin: 10px 0px;
        color: #fe5c2d;
        font-weight: bold;
      "
      >支付</view
    >

    <view class="list-item">
      <view>
        <view class="item-text">
          <view>商品名称:</view>
          <view>{{ bankInfo.bankType }}</view>
        </view>
        <view class="item-text">
          <view>订单编号:</view>
          <view>{{ bankInfo.bankAccount }}</view>
        </view>
        <view class="item-text">
          <view>订单编号:</view>
          <view>{{ bankInfo.accountName }}</view>
        </view>
      </view>
    </view>
    <view class="btn-box">
      <view class="Bnt bg-color" @click="getOrderPay">确认支付</view>
    </view>
    <payKeyboard
      v-if="showKeyBoard"
      title=""
      @success="enterSuccess"
      @close="close"
    ></payKeyboard>
  </view>
</template>

<script>
import payKeyboard from "@/components/mi-payKeyboard/mi-payKeyboard.vue";

export default {
  components: {
    payKeyboard,
  },
  data() {
    return {
      showKeyBoard: false,
      listData: [
        {
          bankType: "中国银行",
          bankAccount: "6222020200000000000",
          accountName: "张晓明",
        },
        {
          bankType: "建设银行",
          bankAccount: "6217003602000000011",
          accountName: "李伟",
        },
        {
          bankType: "工商银行",
          bankAccount: "6222021002000000020",
          accountName: "王俊杰",
        },
        {
          bankType: "农业银行",
          bankAccount: "6228480402560000000",
          accountName: "赵丽华",
        },
        {
          bankType: "交通银行",
          bankAccount: "6222021200000000009",
          accountName: "孙海波",
        },
        {
          bankType: "民生银行",
          bankAccount: "6226610012345678901",
          accountName: "周婷",
        },
        {
          bankType: "浦发银行",
          bankAccount: "6221584012003456789",
          accountName: "吴珊珊",
        },
        {
          bankType: "中信银行",
          bankAccount: "6227901000000000002",
          accountName: "郑浩然",
        },
        {
          bankType: "光大银行",
          bankAccount: "6225204001000000001",
          accountName: "钱雪",
        },
        {
          bankType: "兴业银行",
          bankAccount: "6222589031001234567",
          accountName: "黄子涵",
        },
      ],
      bankInfo: {},
    };
  },
  onLoad() {
    this.getRandomBankInfo();
  },

  methods: {
    // 随机获取一条银行信息
    getRandomBankInfo() {
      const randomIndex = Math.floor(Math.random() * this.listData.length);
      this.bankInfo = this.listData[randomIndex];
    },
    //确定支付
    getOrderPay() {
      this.showKeyBoard = true;
    },
    // 输入正确的回调
    enterSuccess(password) {
      uni.showToast({
        title: "支付成功",
        success: () => {
          setTimeout(() => {
            uni.reLaunch({
              url: "/pages/index/index",
            });
          }, 1000);
        },
      });

      this.showKeyBoard = false;
    },
    // 点击[取消] 关闭输入框 的回调
    close() {
      this.showKeyBoard = false;
    },
  },
};
</script>
<style lang="scss" scoped>
.list-item {
  padding: 12px;
  border-bottom: 1px solid #eee;
  background-color: white;
  margin: 5px 10px;
  border-radius: 5px;
}

.item-text {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
}
.btn-box {
  padding: 0 30rpx;
  position: fixed;
  bottom: 43rpx;
}

.Bnt {
  font-size: 30rpx;
  font-weight: bold;
  color: #fff;
  width: 690rpx;
  height: 86rpx;
  border-radius: 43rpx;
  text-align: center;
  line-height: 86rpx;
}
</style>
