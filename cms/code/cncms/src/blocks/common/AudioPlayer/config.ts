import type { Block } from 'payload'

export const AudioPlayer: Block = {
  slug: 'audio-player',
  interfaceName: 'AudioPlayerBlock',
  labels: {
    singular: { en: 'Audio Player', zh: '音频播放器' },
    plural: { en: 'Audio Players', zh: '音频播放器' },
  },
  fields: [
    {
      name: 'title',
      type: 'text',
      label: { en: 'Title', zh: '标题' },
    },
    {
      name: 'subtitle',
      type: 'text',
      label: { en: 'Subtitle', zh: '副标题' },
    },
    {
      name: 'audio',
      type: 'upload',
      relationTo: 'media',
      required: true,
      label: { en: 'Audio', zh: '音频文件' },
    },
    {
      name: 'duration',
      type: 'number',
      label: { en: 'Duration (seconds)', zh: '时长（秒）' },
    },
  ],
}
