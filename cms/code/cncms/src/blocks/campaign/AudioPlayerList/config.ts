import type { Block } from 'payload'

import { AudioPlayer } from '@/blocks/common/AudioPlayer/config'
import { blockDbName } from '@/utilities/dbName'

export const AudioPlayerList: Block = {
  slug: 'audio-player-list',
  interfaceName: 'AudioPlayerListBlock',
  dbName: blockDbName('audio_player_list'),
  labels: {
    singular: { en: 'Audio Player List', zh: '音频播放器列表' },
    plural: { en: 'Audio Player Lists', zh: '音频播放器列表' },
  },
  fields: [
    {
      name: 'title',
      type: 'text',
      label: { en: 'Title', zh: '标题' },
    },
    {
      name: 'description',
      type: 'textarea',
      label: { en: 'Description', zh: '描述' },
    },
    {
      name: 'audios',
      type: 'blocks',
      label: { en: 'Audio Player List', zh: '音频播放器列表' },
      labels: {
        singular: { en: 'Audio Player', zh: '音频播放器' },
        plural: { en: 'Audio Players', zh: '音频播放器' },
      },
      required: true,
      blocks: [AudioPlayer],
    },
  ],
}

