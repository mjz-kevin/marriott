import { callOneLink } from '../src/app/Components/callOneLink';

describe('callOneLink', () => {
  it('invokes the SDK callback on the happy path', () => {
    const invoke = jest.fn();

    callOneLink(invoke);

    expect(invoke).toHaveBeenCalledTimes(1);
  });

  it('swallows a synchronous SDK throw without a fallback', () => {
    expect(() =>
      callOneLink(() => {
        throw new Error('sdk missing');
      })
    ).not.toThrow();
  });

  it('attaches a no-op catch to a thenable SDK result', async () => {
    const catchFn = jest.fn().mockReturnValue(undefined);
    callOneLink(() => ({ catch: catchFn }));
    expect(catchFn).toHaveBeenCalledTimes(1);

    callOneLink(() => undefined);
    callOneLink(() => 'ok');
    callOneLink(() => ({ catch: 'not-a-function' }));

    await expect(
      new Promise<void>((resolve) => {
        callOneLink(() => Promise.reject(new Error('launch failed')));
        resolve();
      })
    ).resolves.toBeUndefined();
  });
});
