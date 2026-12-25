import { Box } from '@mui/material';
import { alpha } from '@mui/material/styles';

type DiffTextProps = {
  /** `del` for what was there before the change, `ins` for what is there after it. */
  as: 'del' | 'ins';
  children: string;
};

/** A piece of text that a change took out (red, struck through) or put in (green). */
export function DiffText({ as, children }: DiffTextProps) {
  if (!children) return null;
  return (
    <Box
      component={as}
      sx={({ palette }) => ({
        px: 0.5,
        borderRadius: 0.5,
        color: 'text.primary',
        bgcolor: alpha(
          (as === 'del' ? palette.error : palette.success).main,
          0.18,
        ),
        textDecoration: as === 'del' ? 'line-through' : 'none',
        boxDecorationBreak: 'clone',
      })}
    >
      {children}
    </Box>
  );
}
