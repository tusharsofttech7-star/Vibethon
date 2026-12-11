import { Link } from 'react-router-dom';
import { ArrowLeft } from 'lucide-react';
import { Card } from '../components/ui';

export default function NotFoundPage() {
  return (
    <div className="page-container">
      <Card title="Page Not Found" subtitle="The requested route does not exist in this workspace.">
        <Link to="/dashboard" className="ui-btn ui-btn-primary ui-btn-md">
          <ArrowLeft size={15} />
          <span>Back to Dashboard</span>
        </Link>
      </Card>
    </div>
  );
}
