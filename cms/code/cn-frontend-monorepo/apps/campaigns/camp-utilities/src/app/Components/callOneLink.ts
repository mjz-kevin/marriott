export const callOneLink = (invoke: () => unknown) => {
  try {
    const result = invoke();
    if (result && typeof (result as Promise<void>).catch === 'function') {
      (result as Promise<void>).catch(() => undefined);
    }
  } catch {
    // Stay on the page: no fallback URL and no toast.
  }
};
