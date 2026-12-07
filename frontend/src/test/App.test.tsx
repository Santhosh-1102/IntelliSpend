import { fireEvent, render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import App from '../App';

describe('IntelliSpend AI Frontend', () => {
  it('renders landing hero matching design mockup and opens interactive demo workspace', () => {
    render(<App />);

    expect(screen.getByText(/Smarter Money\./i)).toBeInTheDocument();
    expect(screen.getByText(/Brighter Future\./i)).toBeInTheDocument();
    expect(screen.getByText(/₹2,45,000/)).toBeInTheDocument();

    fireEvent.click(screen.getByRole('button', { name: /Watch Demo/i }));
    expect(screen.getByText(/Welcome back, Santhosh/i)).toBeInTheDocument();
    expect(screen.getByText(/Your Spending Trend/i)).toBeInTheDocument();
  });

  it('extracts NLP transaction fields inside Transactions tab', async () => {
    render(<App />);
    fireEvent.click(screen.getByRole('button', { name: /Watch Demo/i }));
    fireEvent.click(screen.getAllByRole('button', { name: /^Transactions$/i })[0]);

    fireEvent.click(screen.getByRole('button', { name: /Extract Fields/i }));
    expect(await screen.findByText(/Confidence 92%/i)).toBeInTheDocument();
  });

  it('opens Sign In modal from header', () => {
    render(<App />);
    fireEvent.click(screen.getByRole('button', { name: /Sign In/i }));
    expect(screen.getByText(/Sign in to IntelliSpend AI/i)).toBeInTheDocument();
  });
});
