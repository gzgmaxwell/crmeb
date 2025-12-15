<template>
  <view :data-theme="theme">
    <tui-skeleton v-if="showSkeleton"></tui-skeleton>
    <view class="new-users copy-data tui-skeleton">
      <view class="mid" style="flex: 1; overflow: hidden">
        <scroll-view scroll-y="true">
          <view class="head borderPad">
            <view class="user-card">
              <view
                class="bg"
                :style="{
                  'background-image': `url(${urlDomain}crmebimage/presets/user_bg.png)`,
                }"
              >
                <view style="text-align: center; font-size: 18px; color: azure"
                  >个人中心</view
                >
                <view class="user-info">
                  <image
                    class="avatar tui-skeleton-rect"
                    :src="userInfo.avatar"
                    v-if="userInfo.avatar"
                    @click="goEdit()"
                  ></image>
                  <image
                    v-else
                    class="avatar tui-skeleton-rect"
                    :src="urlDomain + 'crmebimage/presets/morenT.png'"
                    mode=""
                    @click="goEdit()"
                  ></image>
                  <view class="info">
                    <view class="name" v-if="!isLogin" @tap="openAuto"
                      >请点击登录</view
                    >
                    <view class="name" v-if="userInfo && uid">
                      <view @click="goEdit()">
                        {{
                          userInfo && userInfo.nickname && uid
                            ? userInfo.nickname
                            : ""
                        }}
                      </view>
                      <view
                        class="vip"
                        v-if="userInfo.vipIcon"
                        @click="goEdit()"
                      >
                        <image :src="userInfo.vipIcon" alt=""></image>
                      </view>
                      <view class="vip" v-if="userInfo.isPaidMember">
                        <image
                          :style="{
                            'background-image': `url(${urlDomain}crmebimage/presets/viptu.png)`,
                          }"
                        ></image>
                      </view>
                    </view>
                    <view
                      class="num mt10"
                      v-if="userInfo && userInfo.phone && uid"
                      @click="goEdit()"
                    >
                      <view class="num-txt">{{ userInfo.phone }}</view>
                    </view>
                  </view>
                  <view class="app_set" @click="handleUserSetting()">
                    <text class="iconfont icon-shezhi"></text>
                  </view>
                </view>
              </view>
            </view>

            <view
              class="order-wrapper tui-skeleton-rect"
              :class="userInfo.paidMemberPaidEntrance === 1 ? 'mt34rpx' : ''"
            >
              <view class="order-hd flex">
                <view class="left">订单中心</view>
              </view>
              <view class="order-bd">
                <block v-for="(item, index) in orderMenu" :key="index">
                  <view class="order-item" @click="handleClick(index)">
                    <view class="pic">
                      <text
                        class="iconfont pic_status"
                        :class="item.img"
                      ></text>
                      <text class="order-status-num" v-if="item.num > 0">{{
                        item.num
                      }}</text>
                    </view>
                    <view class="txt tui-skeleton-rect">{{ item.title }}</view>
                  </view>
                </block>
              </view>
            </view>
          </view>
        </scroll-view>
      </view>
    </view>
    <pageFooter></pageFooter>
  </view>
</template>
<script>
let sysHeight = uni.getSystemInfoSync().statusBarHeight + "px";
import { get_app_plat, app_plat } from "@/utils/enum.js";
import Cache from "@/utils/cache";
import { goPage } from "@/libs/iframe.js";
import { BACK_URL, USER_INFO } from "@/config/cache";
import { userCenterInfo, copyrightImageApi } from "@/api/user.js";
import { orderNum } from "@/api/order.js";
import { toLogin } from "@/libs/login.js";
import { mapGetters } from "vuex";
import { getCityList } from "@/utils";
import { tokenIsExistApi } from "@/api/api.js";
// #ifdef H5
import Auth from "@/libs/wechat";
// #endif
import { getShare } from "@/api/public.js";
import { setThemeColor } from "@/utils/setTheme.js";
import animationType from "@/utils/animationType.js";
import { chatConfig } from "@/utils/consumerType.js";
import tuiSkeleton from "@/components/base/tui-skeleton.vue";
import pageFooter from "@/components/pageFooter/index.vue";
const app = getApp();
export default {
  computed: {
    ...mapGetters([
      "isLogin",
      "chatUrl",
      "uid",
      "globalData",
      "bottomNavigationIsCustom",
      "merchantEmployeeList",
    ]),
    compuTotal() {
      return get_app_plat() === app_plat.sell;
    },
    // 计算属性动态生成 orderMenu
    orderMenu() {
      return [
        {
          img: "icon-daifukuan",
          title: this.compuTotal ? "我卖出的" : "我买到的",
        },
        {
          img: "icon-daifahuo",
          title: "已完成",
        },
        {
          img: "icon-daihexiao",
          title: "退换货",
        },
      ];
    },
  },
  data() {
    return {
      urlDomain: this.$Cache.get("imgHost"),
      showSkeleton: true, //骨架屏显示隐
      centerBanner: [],
      duration: 500,
      centerMenu: [],
      servicePic: "",
      sysHeight: sysHeight,
      // #ifdef MP
      pageHeight: "100%",
      // #endif
      // #ifdef H5 || APP-PLUS
      pageHeight: "",
      // #endif
      // #ifdef H5
      isWeixin: Auth.isWeixin(),
      //#endif
      configApi: {}, //分享类容配置
      theme: app.globalData.theme,
      bgColor: "#e93323",
      userInfo: {},
      copyImage: "",
    };
  },
  components: {
    tuiSkeleton,
    pageFooter,
  },
  onLoad() {
    this.servicePic = this.urlDomain + "crmebimage/presets/customer.png";
    this.getTokenIsExist();
    if (this.globalData.isIframe) {
      setTimeout(() => {
        let active;
        document.getElementById("pageIndex").children.forEach((dom) => {
          dom.addEventListener("click", (e) => {
            e.stopPropagation();
            e.preventDefault();
            if (dom === active) return;
            dom.classList.add("borderShow");
            active && active.classList.remove("borderShow");
            active = dom;
          });
        });
      });
    }
    let that = this;
    // #ifdef H5 || APP-PLUS
    that.$set(that, "pageHeight", this.globalData.windowHeight);
    // #endif
    that.$set(that, "centerMenu", this.globalData.centerMenu);
    // #ifdef H5
    //that.shareApi();
    // #endif
    that.bgColor = setThemeColor();
    // #ifdef APP-PLUS
    setTimeout(() => {
      uni.setNavigationBarColor({
        frontColor: "#ffffff",
        backgroundColor: that.bgColor,
      });
    }, 500);
    // #endif
    // #ifdef MP
    uni.setNavigationBarColor({
      frontColor: "#ffffff",
      backgroundColor: that.bgColor,
    });
    // #endif
  },
  onShow: function () {
    if (this.isLogin) {
      this.getUserCenterInfo();
    }
    this.copyrightImage();
    this.showSkeleton = false;
    let that = this;
    if (!that.$Cache.get("cityList")) getCityList();
    // #ifdef H5
    uni.getSystemInfo({
      success: function (res) {
        that.pageHeight = res.windowHeight + "px";
      },
    });
    // #endif
    // #ifdef MP
    let query = uni.createSelectorQuery();
    let dom = query.select(".new-users");
    // #endif
  },
  methods: {
    //我买到的或者我卖出的
    handleClick(index) {
      if (index === 0) {
        uni.navigateTo({
          url: "./components/shopList",
        });
      }
    },

    //校验token是否有效,true为有效，false为无效
    getTokenIsExist() {
      tokenIsExistApi().then((res) => {
        let tokenIsExist = res.data;
        if (!tokenIsExist) {
          this.$store.commit("UPDATE_LOGIN", "");
          this.$store.commit("UPDATE_USERINFO", {});
        }
      });
    },
    copyrightImage() {
      copyrightImageApi()
        .then((res) => {
          if (res.data) {
            this.copyImage = res.data;
          } else {
            this.copyImage = `${this.urlDomain}crmebimage/presets/support.png`;
          }
        })
        .catch((err) => {
          return this.$util.Tips({
            title: err,
          });
        });
    },

    /**
     *
     * 获取个人中心详情
     */
    getUserCenterInfo: function () {
      let that = this;
      //if (this.centerMenu.length) return;
      userCenterInfo()
        .then((res) => {
          let data = res.data;
          this.userInfo = data;
          this.$store.commit("SETUID", data.id);
          that.$set(that, "centerMenu", data.centerMenu);
          if (data.centerBanner) {
            that.centerBanner = data.centerBanner;
          }
          this.$store.commit("UPDATE_USERINFO", {
            avatar: data.avatar,
            nickname: data.nickname,
            phone: data.phone,
          });
          this.$store.commit("SetMerchantEmployeeList", {
            merchantEmployeeList: data.loginResponse
              ? data.loginResponse.merchantEmployeeList
              : [],
          });
          that.$store.commit("LOGIN", {
            token: data.loginResponse.token,
          });
          this.showSkeleton = false;
        })
        .catch((err) => {
          this.showSkeleton = false;
        });
    },
    // 编辑页面
    goEdit() {
      if (this.isLogin == false) {
        this.openAuto();
      } else {
        uni.navigateTo({
          animationType: animationType.type,
          animationDuration: animationType.duration,
          url: "/pages/users/user_info/index",
        });
      }
    },
    // 打开授权
    openAuto() {
      Cache.set(BACK_URL, "");
      toLogin();
    },
    // 去设置页面
    handleUserSetting() {
      if (!this.isLogin) {
        return this.openAuto();
      }
      uni.navigateTo({
        url: "/pages/users/user_setting/index",
      });
    },
  },
};
</script>

<style lang="scss" scoped>
.vipicon {
  background-size: 100% 100%;
}

.mt34rpx {
  margin-top: -34rpx;
}

.svip-box {
  width: 702rpx;
  background-repeat: no-repeat;
  background-size: 702rpx 128rpx;

  .text {
    color: #ffd89c;
  }
}

.num-txt {
  padding: 6rpx 20rpx;
  border-radius: 36rpx;
  background: rgba(255, 255, 255, 0.2);
}

page,
body {
  height: 100%;
}

.ma .mp-header {
  @include main_bg_color(theme);
}

.bg {
  width: 100%;
  background-repeat: no-repeat;
  background-size: 100% 100%;
}

.support {
  width: 219rpx;
  height: 74rpx;
  margin: 20rpx auto;
  display: block;
}

.new-users {
  display: flex;
  flex-direction: column;
  height: 100%;

  .sys-head {
    position: relative;
    width: 100%;
    background: linear-gradient(90deg, $bg-star1 0%, $bg-end1 100%);

    .sys-title {
      z-index: 10;
      position: relative;
      height: 43px;
      text-align: center;
      line-height: 43px;
      font-size: 36rpx;
      color: #ffffff;
    }
  }

  .head {
    width: 100%;
    background-repeat: no-repeat;
    background-size: 100% 100%;
    @include index-gradient(theme);

    .user-card {
      width: 100%;
      margin: 0 auto;
      padding: 35rpx 0 40rpx 0;

      .user-info {
        z-index: 20;
        display: flex;
        align-items: center;
        color: #fff;

        .avatar {
          width: 120rpx;
          height: 120rpx;
          border-radius: 50%;
        }

        .app_set {
          color: #fff;
          width: 140rpx;
          height: 110rpx;
          text-align: right;
          line-height: 110rpx;

          .icon-shezhi {
            font-size: 36rpx;
          }
        }

        .info {
          flex: 1;
          display: flex;
          flex-direction: column;
          justify-content: space-between;
          margin-left: 20rpx;
          padding: 15rpx 0;

          .name {
            display: flex;
            align-items: center;
            color: #fff;
            font-size: 31rpx;

            .vip {
              display: flex;
              align-items: center;
              border-radius: 18px;
              font-size: 20rpx;
              margin-left: 14rpx;

              image {
                width: 27rpx;
                height: 27rpx;
                background-repeat: no-repeat;
                background-size: 100% 100%;
              }
            }
          }

          .num {
            display: flex;
            align-items: center;
            font-size: 26rpx;
            color: rgba(255, 255, 255, 0.6);

            image {
              width: 22rpx;
              height: 23rpx;
              margin-left: 20rpx;
            }
          }
        }
      }

      .num-wrapper {
        z-index: 30;
        position: relative;
        display: flex;
        align-items: center;
        justify-content: space-between;
        margin-top: 30rpx;
        color: #fff;

        .num-item {
          width: 33.33%;
          text-align: center;

          .num {
            font-size: 42rpx;
            font-weight: bold;
          }

          .txt {
            margin-top: 10rpx;
            font-size: 26rpx;
            color: rgba(255, 255, 255, 0.6);
          }
        }
      }

      .sign {
        z-index: 200;
        position: absolute;
        right: -12rpx;
        top: 80rpx;
        display: flex;
        align-items: center;
        justify-content: center;
        width: 120rpx;
        height: 60rpx;
        background: linear-gradient(
          90deg,
          rgba(255, 225, 87, 1) 0%,
          rgba(238, 193, 15, 1) 100%
        );
        border-radius: 29rpx 4rpx 4rpx 29rpx;
        color: #282828;
        font-size: 28rpx;
        font-weight: bold;
      }
    }

    .order-wrapper {
      background-color: #fff;
      border-radius: 14rpx;
      padding: 30rpx 16rpx;
      position: relative;
      z-index: 11;

      .order-hd {
        justify-content: space-between;
        font-size: 30rpx;
        color: #282828;
        margin-bottom: 40rpx;
        padding: 0 16rpx;

        .left {
          color: #282828;
          font-size: 30rpx;
          font-weight: 600;
        }

        .right {
          align-items: center;
          color: #666666;
          font-size: 26rpx;

          .icon-xiangyou {
            margin-left: 5rpx;
            font-size: 24rpx;
          }
        }
      }

      .order-bd {
        display: flex;
        // justify-content: space-between;
        padding: 0;

        .order-item {
          display: flex;
          flex-direction: column;
          justify-content: center;
          align-items: center;
          margin-right: 20px;

          .pic {
            position: relative;
            text-align: center;

            image {
              width: 48rpx;
              height: 48rpx;
            }
          }

          .txt {
            margin-top: 15rpx;
            font-size: 26rpx;
            color: #454545;
          }
        }
      }
    }
  }

  .slider-wrapper {
    margin: 20rpx 0;
    height: 138rpx;

    swiper,
    swiper-item {
      height: 100%;
    }

    image {
      width: 100%;
      height: 100%;
    }
  }

  .user-menus {
    background-color: #fff;
    border-radius: 14rpx;

    .menu-title {
      padding: 30rpx 30rpx 40rpx;
      font-size: 30rpx;
      color: #282828;
      font-weight: 600;
    }

    .list-box {
      display: flex;
      flex-wrap: wrap;
      padding: 0;
    }

    .item {
      position: relative;
      display: flex;
      align-items: center;
      justify-content: space-between;
      flex-direction: column;
      width: 25%;
      margin-bottom: 47rpx;
      font-size: 26rpx;
      color: #333333;

      image {
        width: 52rpx;
        height: 52rpx;
        margin-bottom: 18rpx;
      }

      &:last-child::before {
        display: none;
      }
    }

    button {
      font-size: 28rpx;
    }
  }

  .phone {
    color: #fff;
  }

  .pic_status {
    font-size: 43rpx;
    @include main_color(theme);
  }

  .order-status-num {
    min-width: 13rpx;
    background-color: #fff;
    @include main_color(theme);
    border-radius: 15px;
    position: absolute;
    right: -14rpx;
    top: -15rpx;
    font-size: 20rpx;
    padding: 0 8rpx;
    @include coupons_border_color(theme);
  }
}

.sub_btn {
  width: 690rpx;
  height: 86rpx;
  line-height: 86rpx;
  margin-top: 60rpx;
  background: $theme-color;
  border-radius: 43rpx;
  color: #fff;
  font-size: 28rpx;
  text-align: center;
}
</style>
