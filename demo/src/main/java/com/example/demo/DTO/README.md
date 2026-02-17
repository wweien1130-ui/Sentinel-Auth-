## LoginDTO
### 在LoginDTO中，只是起到一个数据传输对象的作用，用于接收登录请求中的参数。
### 所以没必要添加@TableField(exist=false)注解,如果是在Admin中添加关于验证码的字段,需要添加@TableField(exist=false)注解,表示该字段不存在于数据库表中。
