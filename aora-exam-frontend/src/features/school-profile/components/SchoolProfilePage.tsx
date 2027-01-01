import {
  Alert,
  Avatar,
  Button,
  Card,
  Result,
  Skeleton,
  Typography,
  theme
} from 'antd'
import { isAxiosError } from 'axios'
import { useSchoolProfile } from '@/features/school-profile/hooks/school-profile.hooks.ts'

export function SchoolProfilePage({ schoolSlug }: { schoolSlug: string }) {
  const { token } = theme.useToken()
  const profile = useSchoolProfile(schoolSlug)
  const status = isAxiosError(profile.error)
    ? profile.error.response?.status
    : undefined

  return (
    <main
      className='min-h-screen px-4 py-8 sm:px-6 sm:py-14'
      style={{ backgroundColor: token.colorBgLayout }}
    >
      <div className='mx-auto max-w-3xl'>
        {profile.isPending ? (
          <Card aria-busy='true' aria-label='Đang tải thông tin trường'>
            <Skeleton avatar active paragraph={{ rows: 2 }} />
          </Card>
        ) : status === 404 ? (
          <Result
            status='404'
            title='Không tìm thấy trường'
            subTitle='Kiểm tra lại đường dẫn mà nhà trường đã gửi.'
          />
        ) : status === 400 ? (
          <Result
            status='warning'
            title='Đường dẫn trường không hợp lệ'
            subTitle='Mở lại đường dẫn do nhà trường cung cấp.'
          />
        ) : profile.isError ? (
          <Result
            status='error'
            title='Chưa tải được thông tin trường'
            extra={
              <Button type='primary' onClick={() => void profile.refetch()}>
                Thử lại
              </Button>
            }
          />
        ) : (
          <div className='grid gap-5'>
            <Card>
              <header className='flex items-center gap-4'>
                <Avatar
                  size={56}
                  src={profile.data.logoUrl ?? undefined}
                  style={{ backgroundColor: token.colorPrimary }}
                >
                  {profile.data.name
                    .trim()
                    .split(/\s+/)
                    .slice(0, 2)
                    .map((word) => word.charAt(0))
                    .join('')
                    .toUpperCase()}
                </Avatar>
                <Typography.Title level={1} style={{ margin: 0 }}>
                  {profile.data.name}
                </Typography.Title>
              </header>
            </Card>
            {profile.data.announcement && (
              <Alert
                showIcon
                type='info'
                title='Thông báo của trường'
                description={
                  <span className='whitespace-pre-wrap break-words'>
                    {profile.data.announcement}
                  </span>
                }
              />
            )}
          </div>
        )}
      </div>
    </main>
  )
}
