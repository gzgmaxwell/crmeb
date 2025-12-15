<template>
  <div>
    <el-form :model="ruleForm" :rules="rules" ref="ruleForm" label-width="80px">
      <el-form-item label="姓名:" prop="nickname">
        <el-input v-model.trim="ruleForm.nickname" maxlength="10" show-word-limit clearable></el-input>
      </el-form-item>
      <el-form-item label="登录账号:" prop="account">
        <el-input @input="handleInput" v-model="ruleForm.account" maxlength="11" show-word-limit clearable></el-input>
      </el-form-item>
      <el-form-item label="登录密码:" prop="pwd" v-if="!userInfo.id">
        <el-input v-model.trim="ruleForm.pwd" type="password" clearable show-password></el-input>
      </el-form-item>
      <el-form-item label="确认密码:" prop="qrpassword" v-if="!userInfo.id">
        <el-input v-model.trim="ruleForm.qrpassword" type="password" clearable show-password></el-input>
      </el-form-item>
      <el-form-item label="用户头像：" required>
        <div class="upLoadPicBox" @click="modalPicTap(false)">
          <div v-if="ruleForm.avatar" class="pictrue">
            <img :src="ruleForm.avatar" />
          </div>
          <div v-else class="upLoad">
            <i class="el-icon-camera cameraIconfont" />
          </div>
          <div class="from-tips">请上传1:1的图片</div>
        </div>
      </el-form-item>
    </el-form>
    <div slot="footer" class="dialog-footer-inner">
      <el-button @click="userInfo.callback && userInfo.callback()">取消</el-button>
      <el-button type="primary" @click="submitForm('ruleForm')" v-hasPermi="['platform:user:update']">确认</el-button>
    </div>
  </div>
</template>

<script>
import JSEncrypt from 'jsencrypt';
import { getKey, saveOrUpdateUser } from '@/api/user';
import { Debounce } from '@/utils/validate';
export default {
  name: 'UserEdit',
  props: {
    userInfo: {
      type: Object,
      default: null,
    },
  },
  data() {
    return {
      key: '',
      sign: '',
      ruleForm: {
        nickname: '',
        account: '',
        pwd: '',
        qrpassword: '',
        avatar: '',
      },
      rules: {
        nickname: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        account: [
          { required: true, message: '请输入登录账号', trigger: 'blur' },
          {
            pattern: /^[a-zA-Z0-9]{6,11}$/,
            message: '请输入6-11位数字或字母',
            trigger: 'blur',
          },
        ],
        pwd: [
          { required: true, message: '请输入登录密码', trigger: 'blur' },
          { min: 6, max: 6, message: '密码必须为6位数字', trigger: 'blur' },
          { pattern: /^\d+$/, message: '密码必须为数字', trigger: 'blur' },
        ],
        qrpassword: [
          { required: true, message: '请输入确认密码', trigger: 'blur' },
          {
            validator: (rule, value, callback) => {
              if (value !== this.ruleForm.pwd) {
                callback(new Error('确认密码必须和登录密码一致'));
              } else {
                callback();
              }
            },
            trigger: 'blur',
          },
        ],
      },
    };
  },
  mounted() {
    this.$nextTick(() => {
      this.passwordEncrypt();
    });
    if (this.userInfo.id) {
      this.getInfo();
    }
  },
  methods: {
    handleInput(event) {
      // 移除输入中的空格
      this.ruleForm.account = this.ruleForm.account.replace(/\s+/g, '');
    },
    // 获取加密key
    passwordEncrypt() {
      getKey().then((res) => {
        this.key = res.key;
        this.sign = res.sign;
      });
    },
    getInfo() {
      this.ruleForm.nickname = this.userInfo.nickname;
      this.ruleForm.account = this.userInfo.phone;
      this.ruleForm.avatar = this.userInfo.avatar;
      this.ruleForm.id = this.userInfo.id;
    },
    // 点击上传头像
    modalPicTap(multiple) {
      const _this = this;
      this.$modalUpload(
        function (img) {
          if (!img) return;
          _this.ruleForm.avatar = img[0].sattDir;
        },
        multiple,
        'avatar',
      );
    },
    submitForm: Debounce(function (formName) {
      this.$refs[formName].validate((valid) => {
        if (valid) {
          const encrypt = new JSEncrypt();
          encrypt.setPublicKey(this.key);
          let encryptedPassword = encrypt.encrypt(this.ruleForm.pwd);
          if (!this.ruleForm.avatar) {
            return this.$message.warning('请上传头像');
          }
          if (!this.userInfo.id) {
            const params = {
              nickname: this.ruleForm.nickname,
              account: this.ruleForm.account,
              avatar: this.ruleForm.avatar,
              pwd: encryptedPassword,
              sign: this.sign,
            };
            saveOrUpdateUser(params)
              .then(async (res) => {
                this.$message.success('新增成功');
                this.userInfo.callback(true);
              })
              .catch(() => {});
          } else {
            const params = {
              nickname: this.ruleForm.nickname,
              account: this.ruleForm.account,
              avatar: this.ruleForm.avatar,
              id: this.ruleForm.id,
            };
            saveOrUpdateUser(params)
              .then(async (res) => {
                this.$message.success('编辑成功');
                this.userInfo.callback(true);
              })
              .catch(() => {});
          }
        } else {
          return false;
        }
      });
    }),
  },
};
</script>
