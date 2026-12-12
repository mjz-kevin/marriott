import { ServiceError } from '../utils';

// https://marriottcloud.atlassian.net/wiki/spaces/IPSBH/pages/3563651872/Error+handling+for+H5+rendering?focusedCommentId=3623029593

export const ApiErrorCodes = {
  // didi api internal error code
  '2054': '抱歉，您目前不符合领取条件，领取未成功',
  '2053': '抱歉，您目前不符合领取条件，领取未成功',
  '2052': '抱歉，因系统异常，领取未成功，请稍后再试',
  '2051': '抱歉，您目前不符合领取条件，领取未成功',
  '2050': '您的滴滴出行会员等级已高于出行礼遇卡等级，领取未成功',
  '2002': '抱歉，当前操作风险过高',
  '2001': '抱歉，因系统异常，领取未成功，请稍后再试',
  '2000': '抱歉，因系统异常，领取未成功，请稍后再试',
  // "8" + gateway error status code
  '8503': '抱歉，因系统异常，领取未成功，请稍后再试',
  '8502': '抱歉，因系统异常，领取未成功，请稍后再试',
  '8500': '抱歉，因系统异常，领取未成功，请稍后再试',
  '8401': '抱歉，您目前不符合领取条件，领取未成功',
  // "9" + didi upstream api none-2xx status code
  '9500': '抱歉，因系统异常，领取未成功，请稍后再试',
  '9502': '抱歉，因系统异常，领取未成功，请稍后再试',
  '9429': '抱歉，因系统异常，领取未成功，请稍后再试',
  '9403': '抱歉，您目前不符合领取条件，领取未成功',
  '9401': '抱歉，您目前不符合领取条件，领取未成功',
  '9400': '抱歉，您目前不符合领取条件，领取未成功',
  default: '抱歉，因系统异常，领取未成功，请稍后再试',
};

export const getApiErrorMessages = (errno: string) => {
  const code = String(errno);
  if (code in ApiErrorCodes) {
    return ApiErrorCodes[code as keyof typeof ApiErrorCodes];
  }
  return ApiErrorCodes.default;
};

export const handleDidiBindApiError = (err: Error | ServiceError) => {
  if ('code' in err) {
    const code = err.code || '';
    if (code in ApiErrorCodes) {
      throw new ServiceError({
        code,
        message: ApiErrorCodes[code as keyof typeof ApiErrorCodes],
      });
    } else if (code === '502' || code === 'INTEGRATION_ERROR') {
      const upstreamDidiCode = checkDidiUpstreamApiMessage(err.message);
      if (upstreamDidiCode) {
        throw new ServiceError({
          code: upstreamDidiCode,
          message:
            ApiErrorCodes[upstreamDidiCode as keyof typeof ApiErrorCodes] ??
            ApiErrorCodes.default,
        });
      }
    }
  }
  // not to throw the original error as it may contain codes that are not in the ApiErrorCodes mapping.
  throw new Error(ApiErrorCodes.default);
};

export const checkDidiUpstreamApiMessage = (msg: string) => {
  // example: "DiDi HTTP error 429: {"message":"API rate limit exceeded"}\n"
  const match = msg.match(/^DiDi HTTP error\s+(\d{3}):\s*([\s\S]*)$/);

  if (!match) {
    return null;
  }
  const code = match[1];
  return `9${code}`;
};
