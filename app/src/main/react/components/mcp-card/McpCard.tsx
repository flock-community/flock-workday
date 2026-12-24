import CheckIcon from '@mui/icons-material/Check';
import ContentCopyIcon from '@mui/icons-material/ContentCopy';
import {
  Box,
  Card,
  CardContent,
  CardHeader,
  IconButton,
  Tooltip,
  Typography,
} from '@mui/material';
import { useState } from 'react';
import { addError } from '../../hooks/ErrorHook';

// The OAuth client of flock-auth for MCP clients, and the callback port it knows (oauth_apps in its terraform/variables.tf)
export const MCP_CLIENT_ID = 'workday-mcp';
const MCP_CALLBACK_PORT = 33418;

/** Explains how to connect Claude to the MCP server of Workday, next to the Flock app on the home page. */
export function McpCard() {
  const url = `${window.location.origin}/mcp`;
  const command = `claude mcp add --transport http --client-id ${MCP_CLIENT_ID} --callback-port ${MCP_CALLBACK_PORT} workday ${url}`;

  return (
    <Card
      variant={'outlined'}
      data-testid={'mcp-card'}
      sx={{ borderRadius: '14px' }}
    >
      <CardHeader title={'Workday in Claude'} />
      <CardContent sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
        <Typography color={'text.secondary'}>
          Connect Claude to Workday to look things up and log your hours, leave
          and expenses. Claude works as you, with your rights.
        </Typography>

        <Box>
          <Typography variant={'subtitle2'} component={'h3'}>
            Claude on the web or desktop
          </Typography>
          <Steps>
            <li>In the settings of Claude, add a custom connector.</li>
            <li>
              Fill in this URL:
              <CopyField label={'URL'} value={url} />
            </li>
            <li>
              Under the advanced settings, fill in this client ID and leave the
              secret empty:
              <CopyField label={'client ID'} value={MCP_CLIENT_ID} />
            </li>
            <li>Connect, and log in with your Flock account.</li>
          </Steps>
        </Box>

        <Box>
          <Typography variant={'subtitle2'} component={'h3'}>
            Claude Code
          </Typography>
          <Steps>
            <li>
              Run this command:
              <CopyField label={'command'} value={command} />
            </li>
            <li>
              Type <code>/mcp</code> in Claude Code, choose workday and log in
              with your Flock account.
            </li>
          </Steps>
        </Box>
      </CardContent>
    </Card>
  );
}

function Steps({ children }: { children: React.ReactNode }) {
  return (
    <Box
      component={'ol'}
      sx={{ m: 0, mt: 0.5, pl: 2.5, '& > li + li': { mt: 1 } }}
    >
      {children}
    </Box>
  );
}

function CopyField({ label, value }: { label: string; value: string }) {
  const [copied, setCopied] = useState(false);

  const copy = () =>
    navigator.clipboard
      .writeText(value)
      .then(() => {
        setCopied(true);
        setTimeout(() => setCopied(false), 2000);
      })
      .catch(() => addError(`Could not copy the ${label}`));

  return (
    <Box
      sx={{
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'space-between',
        gap: 1,
        mt: 0.5,
        pl: 1.5,
        pr: 0.5,
        py: 0.5,
        bgcolor: 'action.selected',
        borderRadius: 1,
      }}
    >
      <Box
        component={'code'}
        sx={{ fontSize: '0.8125rem', overflowWrap: 'anywhere' }}
      >
        {value}
      </Box>
      <Tooltip title={copied ? 'Copied!' : 'Copy to clipboard'}>
        <IconButton size={'small'} aria-label={`Copy ${label}`} onClick={copy}>
          {copied ? (
            <CheckIcon fontSize={'small'} />
          ) : (
            <ContentCopyIcon fontSize={'small'} />
          )}
        </IconButton>
      </Tooltip>
    </Box>
  );
}
