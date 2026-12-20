import { useTranslation } from 'react-i18next';
export function LoadingState() { const { t } = useTranslation(); return <p role="status">{t('loading')}</p>; }
export function EmptyState() { const { t } = useTranslation(); return <p>{t('empty')}</p>; }
export function ErrorState({ retry }: { retry?: () => void }) { const { t } = useTranslation(); return <div role="alert">{t('error')} {retry && <button onClick={retry}>{t('retry')}</button>}</div>; }
