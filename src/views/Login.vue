const doLogin = async () => {
  // 1. 发送登录请求
const login = async () => {
  // 核心：第二个参数直接放你的数据对象！Axios 会自动转成 JSON 给后端
  try {
    const res = await axios.post('http://localhost:8080/user/login', {
      id: loginForm.id,      // 确保这里的 key 和你后端 params.get("id") 一致
      password: loginForm.password
    });
    
    if(res.data.code === 200 || res.data.code === 1){
       // 登录成功，存 Token
       localStorage.setItem('token', res.data.data.token);
       // 跳转页面...
    }
  } catch (error) {
    console.error("登录失败", error);
  }
}
  
  if (res.data.code === 200) {
    const { token, role } = res.data.data // 拿到令牌和角色
    
    // 2. 存入本地，后续所有页面都能用
    localStorage.setItem('token', token)
    localStorage.setItem('userRole', role) 

    // 3. 企业级分流跳转
    if (role === 2) {
      router.push('/admin/dashboard') // 总管理员去大屏
    } else if (role === 1) {
      router.push('/merchant/station') // 商家去站长后台
    } else {
      router.push('/client/home')      // 普通车主去用户端
    }
    
    ElMessage.success("欢迎进入智充云平台！")
  }
}