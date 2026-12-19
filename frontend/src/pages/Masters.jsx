import CrudPage from '../components/CrudPage';
const yes = r => (r.active ? 'Yes' : 'No');
export const Categories = () => <CrudPage title="Category" url="/categories" columns={[{ key: 'name', label: 'Name' }]} fields={[{ key: 'name', label: 'Name', required: true }]} />;
export const Hostels = () => <CrudPage title="Hostel" url="/hostels" defaults={{ active: true }}
  columns={[{ key: 'name', label: 'Name' }, { key: 'wardenName', label: 'Warden' }, { key: 'contact', label: 'Contact' }, { key: 'active', label: 'Active', render: yes }]}
  fields={[{ key: 'name', label: 'Hostel name', required: true }, { key: 'address', label: 'Address' }, { key: 'wardenName', label: 'Warden name' }, { key: 'contact', label: 'Contact' }, { key: 'active', label: 'Active', type: 'checkbox' }]} />;
export const Products = () => <CrudPage title="Product" url="/products" defaults={{ active: true }}
  columns={[{ key: 'name', label: 'Name' }, { key: 'categoryName', label: 'Category' }, { key: 'unit', label: 'Unit' }, { key: 'active', label: 'Active', render: yes }]}
  fields={[{ key: 'name', label: 'Product name', required: true }, { key: 'categoryId', label: 'Category', required: true, optionsUrl: '/categories' }, { key: 'unit', label: 'Unit (kg, litre, nos)', required: true }, { key: 'active', label: 'Active', type: 'checkbox' }]} />;
