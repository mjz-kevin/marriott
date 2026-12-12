import {
  MemberDayRenderer,
  memberDayTemplateToViewModel,
  type MemberDayViewModel,
} from '../../member-day/_renderer';

export type MemberDayPageProps = {
  readonly className?: string;
  readonly memberDayTemplate?: unknown;
  readonly page?: MemberDayViewModel;
  readonly showDiagnostics?: boolean;
};

export function MemberDayPage({
  className,
  memberDayTemplate,
  page,
  showDiagnostics = false,
}: MemberDayPageProps) {
  const viewModel = page ?? memberDayTemplateToViewModel(memberDayTemplate);

  return (
    <section className={className} data-organism="member-day-page">
      <MemberDayRenderer page={viewModel} showDiagnostics={showDiagnostics} />
    </section>
  );
}
