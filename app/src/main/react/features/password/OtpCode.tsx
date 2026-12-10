import ContentCopyIcon from '@mui/icons-material/ContentCopy';
import {
  Box,
  Button,
  CircularProgress,
  IconButton,
  Tooltip,
  Typography,
} from '@mui/material';
import { useEffect, useState } from 'react';
import { PasswordClient } from '../../clients/PasswordClient';

type OtpCodeProps = {
  /** Code of the password entry. */
  code: string;
  onCopy: (text: string, what: string) => void;
  onError: (error: unknown) => void;
};

type ShownCode = {
  code: string;
  period: number;
  /** When the code stops being valid, in milliseconds since the epoch. */
  until: number;
};

/** 123456 reads easier as 123 456. */
const grouped = (code: string) =>
  code.length % 2 === 0
    ? `${code.slice(0, code.length / 2)} ${code.slice(code.length / 2)}`
    : code;

/**
 * The one-time password of an entry. It is only asked for when someone wants it, and it
 * goes away when it is no longer valid; nothing keeps asking for codes in the background.
 */
export function OtpCode({ code, onCopy, onError }: OtpCodeProps) {
  const [shown, setShown] = useState<ShownCode | null>(null);
  const [loading, setLoading] = useState(false);
  const [now, setNow] = useState(() => Date.now());

  useEffect(() => {
    if (!shown) return;
    const timer = setInterval(() => {
      const time = Date.now();
      setNow(time);
      if (time >= shown.until) setShown(null);
    }, 500);
    return () => clearInterval(timer);
  }, [shown]);

  const handleShow = () => {
    setLoading(true);
    PasswordClient.otp(code)
      .then((otp) => {
        setNow(Date.now());
        setShown({
          code: otp.code,
          period: otp.period,
          until: Date.now() + otp.remainingSeconds * 1000,
        });
      })
      .catch(onError)
      .finally(() => setLoading(false));
  };

  if (!shown) {
    return (
      <Button size="small" onClick={handleShow} disabled={loading}>
        Show code
      </Button>
    );
  }

  const remaining = Math.max(0, Math.ceil((shown.until - now) / 1000));
  return (
    <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
      <Typography
        component="span"
        data-testid="otp-code"
        sx={{
          fontFamily: 'monospace',
          fontWeight: 600,
          letterSpacing: 1,
          whiteSpace: 'nowrap',
        }}
      >
        {grouped(shown.code)}
      </Typography>
      <Tooltip title={`Valid for ${remaining} more seconds`}>
        <CircularProgress
          variant="determinate"
          size={18}
          thickness={6}
          color={remaining <= 5 ? 'warning' : 'primary'}
          value={(remaining / shown.period) * 100}
          aria-label={`Valid for ${remaining} more seconds`}
        />
      </Tooltip>
      <Tooltip title="Copy code">
        <IconButton
          size="small"
          aria-label="Copy code"
          onClick={() => onCopy(shown.code, 'One-time code')}
        >
          <ContentCopyIcon fontSize="inherit" />
        </IconButton>
      </Tooltip>
    </Box>
  );
}
