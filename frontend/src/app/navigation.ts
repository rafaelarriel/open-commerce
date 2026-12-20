import { Boxes, Building2, Home, Package, Ruler, Tags, Users, ShoppingBag, Factory, Truck, type LucideIcon } from 'lucide-react';
export type NavigationEntry = { label: string; path: string; icon: LucideIcon };
export type Module = { label: string; path: string; icon: LucideIcon; sections: NavigationEntry[] };
export const modules: Module[] = [
  { label: 'home', path: '/', icon: Home, sections: [{ label: 'overview', path: '/', icon: Home }] },
  { label: 'partners', path: '/partners', icon: Users, sections: [{ label: 'allPartners', path: '/partners', icon: Building2 }, { label: 'buyers', path: '/partners/buyers', icon: ShoppingBag }, { label: 'suppliers', path: '/partners/suppliers', icon: Truck }, { label: 'manufacturers', path: '/partners/manufacturers', icon: Factory }] },
  { label: 'catalog', path: '/catalog/items', icon: Boxes, sections: [{ label: 'items', path: '/catalog/items', icon: Package }, { label: 'units', path: '/catalog/units-of-measure', icon: Ruler }, { label: 'attributes', path: '/catalog/attributes', icon: Tags }] },
];
export function activeModule(path: string): Module { return path.startsWith('/partners') ? modules[1] : path.startsWith('/catalog') ? modules[2] : modules[0]; }
export function activeSection(module: Module, path: string): NavigationEntry { return [...module.sections].sort((a, b) => b.path.length - a.path.length).find(section => section.path === path || (section.path !== '/' && path.startsWith(`${section.path}/`))) ?? module.sections[0]; }
