import { useMemo, useState } from 'react';
import { NavLink, useLocation } from 'react-router-dom';
import { ChevronDown } from 'lucide-react';
import clsx from 'clsx';
import { appBrand, brandIcon as BrandIcon, filterNavSections, findSectionByPath, navSections } from '../lib/routing';

export default function Sidebar({ permissions }: { permissions?: string[] }) {
  const { pathname } = useLocation();
  const visibleSections = useMemo(() => filterNavSections(navSections, permissions), [permissions]);
  const activeSection = findSectionByPath(pathname)?.key;
  const [expanded, setExpanded] = useState<Record<string, boolean>>({});

  const openState = useMemo(() => {
    const next = { ...expanded };
    if (activeSection) {
      next[activeSection] = true;
    }
    return next;
  }, [activeSection, expanded]);

  return (
    <aside className="flex flex-col border-r border-slate-200 bg-[#102A43] text-white">
      <div className="flex items-center gap-3 border-b border-white/10 px-6 py-6">
        <BrandIcon size={26} />
        <div>
          <div className="text-sm text-slate-200">{appBrand.eyebrow}</div>
          <div className="text-lg font-bold">{appBrand.title}</div>
        </div>
      </div>
      <nav className="scrollbar-thin flex-1 space-y-3 overflow-auto px-4 py-6">
        {visibleSections.map((section) => {
          const isActive = activeSection === section.key;
          const hasChildren = Boolean(section.children?.length);
          return (
            <div key={section.key} className="space-y-1">
              <div className="flex items-center gap-2">
                <NavLink
                  to={section.path}
                  className={({ isActive: isExactActive }) =>
                    clsx(
                      'flex min-w-0 flex-1 items-center gap-3 rounded-md px-4 py-3 text-left text-sm font-medium transition',
                      isActive || isExactActive ? 'bg-white/12 text-white' : 'text-slate-300 hover:bg-white/6 hover:text-white',
                    )
                  }
                >
                  <section.icon size={18} />
                  <span className="truncate">{section.label}</span>
                </NavLink>
                {hasChildren ? (
                  <button
                    onClick={() => setExpanded((current) => ({ ...current, [section.key]: !openState[section.key] }))}
                    className="rounded-md p-2 text-slate-300 transition hover:bg-white/6 hover:text-white"
                    aria-label={`展开 ${section.label}`}
                  >
                    <ChevronDown size={16} className={clsx('transition', openState[section.key] && 'rotate-180')} />
                  </button>
                ) : null}
              </div>
              {hasChildren && openState[section.key] ? (
                <div className="ml-4 space-y-1 border-l border-white/10 pl-4">
                  {section.children?.map((child) => (
                    <NavLink
                      key={child.key}
                      to={child.path}
                      className={({ isActive: isChildActive }) =>
                        clsx(
                          'block rounded-md px-3 py-2 text-sm transition',
                          isChildActive ? 'bg-white/10 text-white' : 'text-slate-300 hover:bg-white/6 hover:text-white',
                        )
                      }
                    >
                      {child.label}
                    </NavLink>
                  ))}
                </div>
              ) : null}
            </div>
          );
        })}
      </nav>
    </aside>
  );
}
