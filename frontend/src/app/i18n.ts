import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import en from '../locales/en/translation';
import pt from '../locales/pt-BR/translation';
const saved = localStorage.getItem('opencommerce.language');
void i18n.use(initReactI18next).init({ resources: { en: { translation: en }, 'pt-BR': { translation: pt } }, lng: saved === 'pt-BR' || saved === 'en' ? saved : (navigator.language.startsWith('pt') ? 'pt-BR' : 'en'), fallbackLng: 'en', interpolation: { escapeValue: false } });
document.documentElement.lang = i18n.resolvedLanguage ?? 'en';
i18n.on('languageChanged', language => { document.documentElement.lang = language; });
export default i18n;
