import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import * as Tooltip from '@radix-ui/react-tooltip';
import { ChevronLeft, ChevronRight, Globe, Monitor, ArrowRight } from 'lucide-react';
import { Link, NavLink, Route, Routes, useLocation } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { checkHealth } from '../../backend';
import { activeModule, activeSection, modules } from '../../app/navigation';
import { useTheme } from '../../app/theme';
import { Brand } from '../common/Brand';

function ThemeSelector() {
  const { t } = useTranslation(); const { theme, setTheme } = useTheme();
  return <label className="selector"><Monitor size={16} aria-hidden="true"/><span className="sr-only">{t('theme')}</span><select aria-label={t('theme')} value={theme} onChange={event => setTheme(event.target.value as typeof theme)}><option value="system">{t('system')}</option><option value="light">{t('light')}</option><option value="dark">{t('dark')}</option></select></label>;
}
function LanguageSelector() {
  const { t, i18n } = useTranslation();
  return <label className="selector"><Globe size={16} aria-hidden="true"/><span className="sr-only">{t('language')}</span><select aria-label={t('language')} value={i18n.resolvedLanguage} onChange={event => { localStorage.setItem('opencommerce.language', event.target.value); void i18n.changeLanguage(event.target.value); }}><option value="en">English</option><option value="pt-BR">Português</option></select></label>;
}
function HomePage({ health, retry }: { health: string; retry: () => void }) {
  const { t } = useTranslation();
  return <><div className="welcome"><Brand/><h1>{t('welcome')}</h1><p>{t('intro')}</p><div className="health-line"><span className={`status-dot ${health}`}/><span>{t(health)}</span>{health === 'unavailable' && <button className="text-button" onClick={retry}>{t('retry')}</button>}</div></div><section className="areas"><h2>{t('areas')}</h2>{modules.slice(1).map(module => <Link className="area-link" key={module.label} to={module.path}><module.icon size={18}/><span><strong>{t(module.label)}</strong><small>{t(module.label === 'partners' ? 'explorePartners' : 'exploreCatalog')}</small></span><ArrowRight size={16}/></Link>)}</section></>;
}
function DevelopmentPage() { const { t } = useTranslation(); return <div className="development"><h2>{t('development')}</h2><p>{t('developmentText')}</p></div>; }
export function AppShell() {
  const { t } = useTranslation(); const location = useLocation();
  const [collapsed, setCollapsed] = useState(() => localStorage.getItem('opencommerce.sidebar') === 'collapsed');
  const health = useQuery({ queryKey: ['health'], queryFn: ({ signal }) => checkHealth(signal), refetchInterval: 15000 });
  const status = health.isPending ? 'connecting' : !health.isError && health.data === true ? 'connected' : 'unavailable';
  const current = activeModule(location.pathname); const section = activeSection(current, location.pathname);
  const toggle = () => { setCollapsed(value => { localStorage.setItem('opencommerce.sidebar', value ? 'expanded' : 'collapsed'); return !value; }); };
  return <div className="app-shell">
    <header className="header"><Link to="/" aria-label="OpenCommerce"><Brand/></Link><div className="header-tools"><LanguageSelector/><ThemeSelector/></div></header>
    <nav className="module-nav" aria-label={t('navigation')}>{modules.map(module => <NavLink key={module.label} to={module.path} className={current.label === module.label ? 'module-link selected' : 'module-link'}><module.icon size={17}/><span>{t(module.label)}</span></NavLink>)}</nav>
    <div className="shell-body"><aside className={collapsed ? 'sidebar collapsed' : 'sidebar'}><nav aria-label={t('sidebar')}><Tooltip.Provider delayDuration={300}>{current.sections.map(entry => <Tooltip.Root key={entry.path}><Tooltip.Trigger asChild><NavLink to={entry.path} aria-label={t(entry.label)} className={section.path === entry.path ? 'side-link selected' : 'side-link'}><entry.icon size={18}/>{!collapsed && <span>{t(entry.label)}</span>}</NavLink></Tooltip.Trigger>{collapsed && <Tooltip.Portal><Tooltip.Content className="tooltip" side="right" sideOffset={8}>{t(entry.label)}<Tooltip.Arrow className="tooltip-arrow"/></Tooltip.Content></Tooltip.Portal>}</Tooltip.Root>)}</Tooltip.Provider></nav><button className="collapse-button" onClick={toggle} aria-label={t(collapsed ? 'expand' : 'collapse')} title={t(collapsed ? 'expand' : 'collapse')}>{collapsed ? <ChevronRight size={17}/> : <ChevronLeft size={17}/>}</button></aside>
      <main className="workspace"><nav className="breadcrumbs" aria-label={t('breadcrumb')}><Link to={current.path}>{t(current.label)}</Link><span>/</span><span>{t(section.label)}</span></nav><div className="page-heading"><h1>{t(section.label)}</h1></div><Routes><Route path="/" element={<HomePage health={status} retry={() => void health.refetch()}/>} /><Route path="*" element={<DevelopmentPage/>}/></Routes></main>
    </div><footer className="status-bar" aria-label={t('status')}><span className={`status-dot ${status}`}/>{t(status)}</footer>
  </div>;
}
