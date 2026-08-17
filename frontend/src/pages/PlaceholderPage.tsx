import { Panel, SectionTitle } from '../components/ui';

export default function PlaceholderPage({ title, desc }: { title: string; desc: string }) {
  return (
    <Panel className="p-6">
      <SectionTitle title={title} desc={desc} />
    </Panel>
  );
}
