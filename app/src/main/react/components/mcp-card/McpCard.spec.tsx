import {
  cleanup,
  fireEvent,
  render,
  screen,
  waitFor,
} from '@testing-library/react';
import '@testing-library/jest-dom';
import { McpCard } from './McpCard';

describe('McpCard', () => {
  const writeText = jest.fn().mockResolvedValue(undefined);

  beforeEach(() => {
    Object.assign(navigator, { clipboard: { writeText } });
  });

  afterEach(() => {
    cleanup();
    writeText.mockClear();
  });

  it('gives the URL of this Workday, the client ID and the command to copy', async () => {
    render(<McpCard />);
    const url = `${window.location.origin}/mcp`;

    for (const [label, value] of [
      ['Copy URL', url],
      ['Copy client ID', 'workday-mcp'],
      [
        'Copy command',
        `claude mcp add --transport http --client-id workday-mcp --callback-port 33418 workday ${url}`,
      ],
    ]) {
      expect(screen.getByText(value)).toBeInTheDocument();
      fireEvent.click(screen.getByRole('button', { name: label }));
      await waitFor(() => expect(writeText).toHaveBeenLastCalledWith(value));
    }
  });
});
