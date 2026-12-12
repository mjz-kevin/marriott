export type FetchCmsPageByPathParams = {
  path: string; // path consists of slug and id: /<slug>/<id>
  // channel?: string;
  locale?: string;
  draft?: boolean;
};

export async function getPageByPath({
  path,
  // channel,
  locale = 'zh_CN',
  draft = false,
}: FetchCmsPageByPathParams) {
  // FIXME this is for testing purpose only, we should replace it with real API endpoint and remove the hardcoded localhost URL
  return fetch(
    `http://localhost:3000/api/${path}?locale=${locale}&draft=${draft}`
  )
    .then((res) => {
      if (!res.ok) {
        throw new Error(`Failed to fetch CMS page: ${res.statusText}`);
      }
      return res.json();
    })
    .catch((error) => {
      console.error('Error fetching CMS page:', error);
      throw error;
    });
}

export default getPageByPath;
