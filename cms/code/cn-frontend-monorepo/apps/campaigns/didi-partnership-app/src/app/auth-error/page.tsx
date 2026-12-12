import { ErrorComponent } from '@marriott/didi-partnership-components/molecules';

export const revalidate = 1800;

export default function AuthError() {
  return (
    <ErrorComponent
      title="跳转失败"
      description="抱歉，当前暂无法查看活动详情，请登录万豪旅享家®会员账号后重试"
    />
  );
}
