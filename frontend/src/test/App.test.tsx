import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import App from '../App';
import { OverviewView } from '../components/workspace/OverviewView';
import { DEMO_ANALYTICS } from '../data/demoData';

describe('IntelliSpend AI Frontend', () => {
  it('renders landing hero matching design mockup and opens interactive demo workspace', async () => {
    render(<App />);

    expect(screen.getByText(/Smarter Money\./i)).toBeInTheDocument();
    expect(screen.getByText(/Brighter Future\./i)).toBeInTheDocument();
    expect(screen.getByText(/₹2,45,000/)).toBeInTheDocument();

    fireEvent.click(screen.getByRole('button', { name: /Watch Demo/i }));
    expect(await screen.findByText(/Welcome back, Santhosh/i)).toBeInTheDocument();
    expect(await screen.findByText(/Your Spending Trend/i)).toBeInTheDocument();
  });

  it('suggests adding account details on overview when user has zero accounts', () => {
    const onNavigate = vi.fn();
    render(
      <OverviewView
        userName="Santhosh"
        accountsCount={0}
        analytics={DEMO_ANALYTICS}
        transactions={[]}
        budgets={[]}
        notifications={[]}
        onNavigate={onNavigate}
      />
    );

    expect(screen.getByText(/Add Your First Account Details/i)).toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', { name: /Add Account Details/i }));
    expect(onNavigate).toHaveBeenCalledWith('accounts');
  });

  it('extracts NLP transaction fields and uses custom dropdown inside Transactions tab', async () => {
    render(<App />);
    fireEvent.click(screen.getByRole('button', { name: /Watch Demo/i }));
    await screen.findByText(/Welcome back, Santhosh/i);

    fireEvent.click(screen.getAllByRole('button', { name: /^Transactions$/i })[0]);

    const typeDropdown = await screen.findByRole('button', { name: /Select Transaction Type/i });
    fireEvent.click(typeDropdown);
    fireEvent.click(screen.getByRole('option', { name: 'Income' }));

    fireEvent.click(screen.getByRole('button', { name: /Extract Fields/i }));
    await waitFor(() => expect(screen.getByText(/Confidence 92%/i)).toBeInTheDocument());
  });

  it('toggles light and dark themes cleanly', () => {
    render(<App />);
    const toggle = screen.getByRole('button', { name: /Toggle color theme/i });
    expect(document.documentElement.classList.contains('dark')).toBe(true);
    fireEvent.click(toggle);
    expect(document.documentElement.classList.contains('dark')).toBe(false);
    fireEvent.click(toggle);
    expect(document.documentElement.classList.contains('dark')).toBe(true);
  });

  it('opens Sign In modal from header', () => {
    render(<App />);
    fireEvent.click(screen.getByRole('button', { name: /Sign In/i }));
    expect(screen.getByText(/Sign in to IntelliSpend AI/i)).toBeInTheDocument();
  });
});
