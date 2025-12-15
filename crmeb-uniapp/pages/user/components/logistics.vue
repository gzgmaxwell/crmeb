<template>
	<view>
		<view style="width: 100%; height: 45px">
			<view style="display: flex; align-items: center; justify-content: space-between; padding: 0 10px">
				<view style="line-height: 45px" class="iconfont icon-xiangzuo" @click="goback()"></view>
				<view style="text-align: center; flex: 1; line-height: 45px">物流</view>
			</view>
		</view>
		<view class="item-content">
			<view class="text">
				<h4 style="padding: 5px 0px">承运公司: {{ expressName }}</h4>
				<h4 style="padding: 5px 0px">运单号: {{ expressNo }}</h4>
			</view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			expressNo: '',
			expressName: ''
		};
	},
	onLoad(val) {
		this.expressNo = val.expressNo;
		this.expressName = val.expressName;
	},
	methods: {
		goback() {
			return history.back();
		}
	}
};
</script>

<style lang="scss" scoped>
.item-content {
	display: flex;
	align-items: center;
	margin: 5px;
	padding: 5px;
	background-color: white;
	border-radius: 5px;
}

.text {
	color: #333;
	line-height: 1.5;
	flex: 1;
	margin-left: 20px;
}

.item-image {
	width: 78px;
	height: 78px;
	border-radius: 8px;
	object-fit: cover; /* 确保图片按比例裁剪 */
}
</style>
