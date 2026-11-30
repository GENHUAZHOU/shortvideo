import { Text, View } from '@tarojs/components'

interface EmptyStateProps {
  icon?: string
  title: string
  description?: string
  actionText?: string
  onAction?: () => void
}

/** 通用空状态：无数据 / 无网络 / 无结果场景 */
export default function EmptyState({
  icon = '空',
  title,
  description,
  actionText,
  onAction
}: EmptyStateProps) {
  return (
    <View
      style={{
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'center',
        padding: '48px 24px'
      }}
    >
      <View
        style={{
          width: 64,
          height: 64,
          borderRadius: 32,
          backgroundColor: '#2c2c34',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center'
        }}
      >
        <Text style={{ color: '#888', fontSize: 24 }}>{icon}</Text>
      </View>
      <Text style={{ color: '#fff', fontSize: 15, marginTop: 16 }}>{title}</Text>
      {description ? (
        <Text style={{ color: '#888', fontSize: 12, marginTop: 8, textAlign: 'center' }}>
          {description}
        </Text>
      ) : null}
      {actionText ? (
        <View
          onClick={onAction}
          style={{
            marginTop: 20,
            padding: '8px 24px',
            borderRadius: 20,
            border: '1px solid #fe2c55'
          }}
        >
          <Text style={{ color: '#fe2c55', fontSize: 13 }}>{actionText}</Text>
        </View>
      ) : null}
    </View>
  )
}
