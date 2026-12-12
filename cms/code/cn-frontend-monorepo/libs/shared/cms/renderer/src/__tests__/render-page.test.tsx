import { render, screen } from '@testing-library/react';
import '@testing-library/jest-dom';
import RenderPage from '../render-page';

describe('RenderPage', () => {
  it('should render the correct text content "CMS Render Page"', () => {
    // Arrange & Act
    render(<RenderPage />);

    // Assert
    const contentElement = screen.getByText(/CMS Render Page/i);
    expect(contentElement).toBeInTheDocument();
  });

  it('should be wrapped in a div element', () => {
    // Act
    const { container } = render(<RenderPage />);

    // Assert
    expect(container.firstChild?.nodeName).toBe('DIV');
  });
});
