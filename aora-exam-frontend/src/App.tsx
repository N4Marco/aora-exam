import { QueryClientProvider } from '@tanstack/react-query'
import { RouterProvider } from '@tanstack/react-router'
import { App as AntdApp, ConfigProvider } from 'antd'
import { schoolTheme } from '@/config/school-theme.ts'
import { queryClient } from '@/lib/query-client.ts'
import { router } from '@/router.tsx'

export default function App() {
  return (
    <ConfigProvider theme={schoolTheme}>
      <AntdApp>
        <QueryClientProvider client={queryClient}>
          <RouterProvider router={router} />
        </QueryClientProvider>
      </AntdApp>
    </ConfigProvider>
  )
}
