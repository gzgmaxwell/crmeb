<template>
  <el-dialog
    v-if="dialogVisible"
    :title="editData.id ? '编辑商品' : '新建商品'"
    :visible.sync="dialogVisible"
    :before-close="handleClose"
    :closeOnClickModal="false"
    width="600px"
  >
    <el-form
      ref="dataForm"
      :model="dataForm"
      label-width="75px"
      v-if="dialogVisible"
      :rules="rules"
      v-loading="loadingFrom"
    >
      <el-form-item label="商品名称：" prop="name">
        <el-input v-model.trim="dataForm.name" placeholder="请输入商品名称" />
      </el-form-item>
      <el-form-item label="商品分类：" prop="categoryId">
        <el-cascader
          ref="cascader"
          v-model="dataForm.categoryId"
          :options="adminProductClassify"
          :props="categoryProps"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="商品封面：">
        <div class="upLoadPicBox">
          <div class="image-grid">
            <div v-for="(img, index) in sliderImage" :key="index" class="pictrue">
              <img :src="img" alt="Image" />
              <!-- 删除按钮 -->
              <div class="delete-btn" @click="removeImage(index)">
                <div class="text">删除</div>
              </div>
            </div>
            <div>
              <el-button @click="modalPicTap(true)">添加图片</el-button>
            </div>
          </div>
        </div>
      </el-form-item>

      <el-form-item label="购买价:" prop="cost">
        <el-input v-model="dataForm.cost" placeholder="请输入出售价" />
      </el-form-item>
      <el-form-item label="出售价:" prop="price">
        <el-input v-model="dataForm.price" placeholder="请输入出售价" />
      </el-form-item>
      <el-form-item label="产品详情：">
        <div class="upLoadPicBox">
          <div class="image-grid">
            <div v-for="(img, index) in intro" :key="index" class="pictrue">
              <img :src="img" alt="Image" />
              <!-- 删除按钮 -->
              <div class="delete-btn" @click="removeProductImage(index)">
                <div class="text">删除</div>
              </div>
            </div>
            <div>
              <el-button @click="productModalPicTap(true)">添加图片</el-button>
            </div>
          </div>
        </div>
      </el-form-item>
      <el-form-item label="销量:" prop="sales">
        <el-input v-model="dataForm.sales" placeholder="请输入销量" />
      </el-form-item>
    </el-form>
    <span slot="footer">
      <el-button @click="handleClose('dataForm')">取消</el-button>
      <el-button
        type="primary"
        v-hasPermi="['platform:product:brand:add', 'platform:product:brand:update']"
        :loading="loading"
        @click="onsubmit('dataForm')"
        >保存</el-button
      >
    </span>
  </el-dialog>
</template>

<script>
import { productSave } from '@/api/product';
import { mapGetters } from 'vuex';
export default {
  name: 'creatClassify',
  props: {
    editData: {
      type: Object,
      default: () => {
        return {};
      },
    },
  },
  computed: {
    ...mapGetters(['adminProductClassify']),
  },
  data() {
    return {
      categoryProps: {
        value: 'id',
        label: 'name',
        children: 'childList',
        expandTrigger: 'hover',
        checkStrictly: false,
        emitPath: false,
        multiple: true,
      },
      dialogVisible: false,
      treeList: [],
      loading: false,
      loadingFrom: false,
      rules: {
        name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
        categoryId: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
        cost: [
          { required: true, message: '请输入购买价格', trigger: 'blur' },
          {
            pattern: /^(\d+)(\.\d{1,2})?$/,
            message: '请输入有效的数字，最多两位小数',
            trigger: 'blur',
          },
        ],
        price: [
          { required: true, message: '请输入出售价格', trigger: 'blur' },
          {
            pattern: /^(\d+)(\.\d{1,2})?$/,
            message: '请输入有效的数字，最多两位小数',
            trigger: 'blur',
          },
        ],
        sales: [
          { required: true, message: '请输入销量', trigger: 'blur' },
          {
            pattern: /^[0-9]\d*$/,
            message: '请输入整数',
            trigger: 'blur',
          },
        ],
      },
      dataForm: { ...this.editData },
      sliderImage: [],
      intro: [],
    };
  },
  watch: {
    editData: {
      handler: function (val) {
        this.dataForm = {
          ...val,
        };
        this.sliderImage = val.sliderImage ? JSON.parse(val?.sliderImage) : [];
        this.intro = val.intro ? JSON.parse(val?.intro) : [];
      },
      deep: true,
    },
  },

  methods: {
    // 删除图片
    removeImage(index) {
      this.sliderImage.splice(index, 1); // 删除对应索引的图片
    },
    // 删除产品详情
    removeProductImage(index) {
      this.intro.splice(index, 1); // 删除对应索引的图片
    },
    modalPicTap(multiple) {
      const _this = this;
      this.$modalUpload(
        function (img) {
          if (!img) return;
          if (img.length > 6) return this.$message.warning('最多选择6张图片！');
          if (img.length + _this.sliderImage.length > 6) return this.$message.warning('最多选择6张图片！');
          img.map((item) => {
            _this.sliderImage.push(item.sattDir);
          });
        },
        multiple,
        'store',
        '2',
      );
    },
    //产品详情
    productModalPicTap(multiple) {
      const _this = this;
      this.$modalUpload(
        function (img) {
          if (!img) return;
          if (img.length > 20) return this.$message.warning('最多选择20张图片！');
          if (img.length + _this.intro.length > 20) return this.$message.warning('最多选择20张图片！');
          img.map((item) => {
            _this.intro.push(item.sattDir);
          });
        },
        multiple,
        'store',
        '2',
      );
    },

    handleClose() {
      this.$refs['dataForm'].resetFields();
      this.sliderImage = this.editData.sliderImage ? JSON.parse(this.editData?.sliderImage) : [];
      this.intro = this.editData.intro ? JSON.parse(this.editData?.intro) : [];
      this.$nextTick(() => {
        this.dialogVisible = false;
      });
    },
    onClose() {
      this.$refs['dataForm'].resetFields();
      this.$nextTick(() => {
        this.dialogVisible = false;
      });
      this.loading = false;
      this.$emit('getList');
      localStorage.removeItem('productBrand');
    },
    onsubmit(formName) {
      this.$refs[formName].validate((valid) => {
        if (!this.sliderImage.length) {
          return this.$message.warning('请上传商品封面');
        }
        if (!this.intro.length) {
          return this.$message.warning('请上传产品详情图');
        }
        if (valid) {
          this.loading = true;
          this.dataForm.categoryId = this.dataForm.categoryId.toString();
          let params = {};
          if (!this.dataForm.id) {
            params = {
              ...this.dataForm,
              sliderImage: JSON.stringify(this.sliderImage),
              intro: JSON.stringify(this.intro),
              type: 0,
            };
            productSave(params)
              .then((res) => {
                this.$message.success('新增成功');
                this.onClose();
              })
              .catch(() => {
                this.loading = false;
              });
          } else {
            params = {
              ...this.dataForm,
              sliderImage: JSON.stringify(this.sliderImage),
              intro: JSON.stringify(this.intro),
            };
            productSave(params)
              .then((res) => {
                this.$message.success('编辑成功');
                this.onClose();
              })
              .catch(() => {
                this.loading = false;
              });
          }
        } else {
          return false;
        }
      });
    },
  },
};
</script>

<style scoped lang="scss">
.upLoadPicBox {
  display: flex;
  align-items: center;
  justify-content: flex-start;
  flex-wrap: wrap;
}

.image-grid {
  display: flex;
  margin-bottom: 5px;
  flex-wrap: wrap;
  align-items: center;
}

.pictrue {
  position: relative;
  width: 60px;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-right: 5px;
}

img {
  width: 100%;
  height: 100%;
}
/* 删除按钮的样式 */
.delete-btn {
  width: 100%;
  height: 100%;
  position: absolute;
  top: 50%;
  left: 50%;
  background-color: rgba(0, 0, 0, 0.5);
  color: white;
  border-radius: 3px;
  cursor: pointer;
  transform: translate(-50%, -50%);
  opacity: 0;
  transition: opacity 0.3s ease;
  .text {
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
  }
}

/* 鼠标悬停时显示删除按钮 */
.pictrue:hover .delete-btn {
  opacity: 1;
}
</style>
