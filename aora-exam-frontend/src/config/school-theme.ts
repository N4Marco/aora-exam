import type { ThemeConfig } from 'antd'

export const schoolTheme = {
  token: {
    colorPrimary: '#1E40AF',
    colorPrimaryHover: '#2563EB',
    colorPrimaryActive: '#1D4ED8',
    colorInfo: '#3B82F6',
    colorSuccess: '#10B981',
    colorWarning: '#F59E0B',
    colorError: '#EF4444',
    colorTextBase: '#0F172A',
    colorBgBase: '#FFFFFF',
    colorBgContainer: '#FFFFFF',
    colorBgLayout: '#F8FAFC',
    borderRadius: 6,
    borderRadiusLG: 8,
    borderRadiusSM: 4,
    fontFamily:
      '"Be Vietnam Pro", Inter, -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif',
    fontSize: 14
  },
  components: {
    Button: { controlHeight: 38, fontWeight: 500 },
    Input: { controlHeight: 38 },
    Select: { controlHeight: 38 },
    Table: {
      headerBg: '#F1F5F9',
      headerColor: '#1E293B',
      cellPaddingInline: 12,
      cellPaddingBlock: 10
    },
    Card: {
      boxShadowTertiary:
        '0 1px 3px 0 rgb(0 0 0 / 0.1), 0 1px 2px -1px rgb(0 0 0 / 0.1)'
    }
  }
} satisfies ThemeConfig
