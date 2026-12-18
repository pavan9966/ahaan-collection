import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { api } from '../services/api';
import { useAuth } from '../context/AuthContext';
import DashboardSidebar, { DASHBOARD_MENU_ITEMS } from '../components/DashboardSidebar';
import HeroBanner, { HERO_THEME_PRESETS } from '../components/HeroBanner';
import SearchableSelect from '../components/SearchableSelect';
import { formatReturnStatusLabel } from '../components/OrderTimeline';
import { resolveMediaUrl } from '../utils/mediaUrl';
import defaultSareeImg from '../assets/products/default-saree.jpg';
import styles from './DashboardPage.module.css';

const TAB_ACCESS = Object.fromEntries(DASHBOARD_MENU_ITEMS.map((item) => [item.id, item.roles]));

const FABRIC_OPTIONS = [
  'Pure Silk', 'Kanjeevaram Silk', 'Banarasi Silk', 'Tussar Silk', 'Soft Silk',
  'Raw Silk', 'Mysore Silk', 'Paithani Silk', 'Pochampally Ikat', 'Patola Silk',
  'Chanderi Silk', 'Maheshwari Silk', 'Muga Silk', 'Eri Silk', 'Mulberry Silk',
  'Organza', 'Georgette', 'Chiffon', 'Crepe', 'Cotton', 'Handloom Cotton',
  'Linen', 'Khadi', 'Tissue', 'Brocade', 'Velvet', 'Net', 'Satin',
  'Art Silk', 'Cotton Silk', 'Jute Silk', 'Muslin'
];

const PRODUCT_TYPE_OPTIONS = [
  { value: 'SAREE', label: 'SAREE' },
  { value: 'DRESS', label: 'DRESS' }
];

const OCCASION_OPTIONS = [
  'Festive', 'Wedding', 'Bridal', 'Party', 'Casual', 'Office', 'Daily Wear'
];

const WORK_TYPE_OPTIONS = [
  'Zari', 'Zardozi', 'Brocade', 'Ikat', 'Chikankari', 'Embroidery', 'Printed', 'Handloom', 'Plain'
];

export default function DashboardPage() {
  const { user, isAdmin, logout } = useAuth();
  const { tab: routeTab } = useParams();
  const navigate = useNavigate();

  const role = user?.role || '';
  const allowedTabs = Object.keys(TAB_ACCESS).filter((t) => TAB_ACCESS[t].includes(role));
  const initialTab = routeTab && allowedTabs.includes(routeTab) ? routeTab : 'overview';

  const [tab, setTab] = useState(initialTab);
  const [metrics, setMetrics] = useState(null);
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [orders, setOrders] = useState([]);
  const [orderStatusFilter, setOrderStatusFilter] = useState('');
  const [orderQuickMode, setOrderQuickMode] = useState('ALL'); // ALL | TODAY | PENDING
  const [orderSearch, setOrderSearch] = useState('');
  const [noteDrafts, setNoteDrafts] = useState({});
  const [returnsList, setReturnsList] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [coupons, setCoupons] = useState([]);
  const [cmsItems, setCmsItems] = useState([]);
  const [supportTickets, setSupportTickets] = useState([]);
  const [ticketReplies, setTicketReplies] = useState({});
  const [auditLogs, setAuditLogs] = useState([]);
  const [stockDrafts, setStockDrafts] = useState({});
  const [reportType, setReportType] = useState('sales');
  const [reportFrom, setReportFrom] = useState('');
  const [reportTo, setReportTo] = useState('');
  const [reportData, setReportData] = useState(null);
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const [editingProductId, setEditingProductId] = useState(null);
  const [formMedia, setFormMedia] = useState([]);
  const [newProduct, setNewProduct] = useState({
    name: '', slug: '', categoryId: '', productType: '', fabric: '',
    occasion: '', workType: '', basePrice: '', mrp: '',
    sku: '', colour: '', size: 'FREE_SIZE', stock: 10, description: ''
  });
  const [newCategory, setNewCategory] = useState({ name: '', slug: '', parentId: '', returnWindowDays: 7 });

  const [editingCouponId, setEditingCouponId] = useState(null);
  const [newCoupon, setNewCoupon] = useState({
    code: '', discountType: 'PERCENTAGE', discountValue: 10, minOrderValue: 1000, usageLimit: 100,
    validFrom: '2026-01-01T00:00:00', validUntil: '2027-12-31T23:59:59', active: true, displayOnStorefront: false
  });

  const [editingCmsId, setEditingCmsId] = useState(null);
  const [newCms, setNewCms] = useState({ title: '', slug: '', placement: 'HERO_SLIDER', content: '', imageUrl: '', linkUrl: '', themeColor: '#5e1322', badgeText: '', imageOnly: false, status: 'PUBLISHED' });
  const [cmsFilterPlacement, setCmsFilterPlacement] = useState('');
  const [cmsUploading, setCmsUploading] = useState(false);
  const [lightboxImageUrl, setLightboxImageUrl] = useState(null);
  const [staffPwd, setStaffPwd] = useState({ currentPassword: '', newPassword: '', confirmPassword: '' });
  const [staffUsers, setStaffUsers] = useState([]);
  const [editingStaffId, setEditingStaffId] = useState(null);
  const [staffForm, setStaffForm] = useState({
    name: '', email: '', phone: '', role: 'CATALOGUE_MANAGER', status: 'ACTIVE', password: ''
  });

  useEffect(() => {
    document.title = 'Dashboard | Ahaan Collection';
  }, []);

  useEffect(() => {
    setMsg('');
    setErr('');
  }, [tab]);

  useEffect(() => {
    if (!isAdmin) return;
    if (routeTab) {
      if (allowedTabs.includes(routeTab)) {
        setTab(routeTab);
      } else {
        navigate('/dashboard', { replace: true });
      }
    }
  }, [routeTab, role, isAdmin, navigate]);

  useEffect(() => {
    setMsg('');
    setErr('');
  }, [tab]);

  useEffect(() => {
    if (!isAdmin) return;
    api.get('/admin/dashboard').then(setMetrics).catch(() => {});

    if (TAB_ACCESS.products.includes(role)) {
      loadProducts();
      api.get('/catalog/categories').then((cats) => {
        setCategories([...(cats || [])].sort((a, b) => Number(b.id || 0) - Number(a.id || 0)));
      }).catch(() => {});
    }
    if (TAB_ACCESS.orders.includes(role)) {
      loadOrders();
      api.get('/admin/returns').then(setReturnsList).catch(() => {});
      api.get('/admin/customers').then(setCustomers).catch(() => {});
      api.get('/admin/support/tickets').then(setSupportTickets).catch(() => {});
    }
    if (TAB_ACCESS.coupons.includes(role)) {
      api.get('/admin/coupons').then(setCoupons).catch(() => {});
      api.get('/admin/cms').then(setCmsItems).catch(() => {});
    }
    if (TAB_ACCESS.audit.includes(role)) {
      api.get('/admin/audit-logs').then(setAuditLogs).catch(() => {});
    }
    if (TAB_ACCESS['staff-users'].includes(role)) {
      api.get('/admin/staff').then(setStaffUsers).catch(() => {});
    }
  }, [isAdmin, role]);

  function loadProducts() {
    api.get('/admin/products').then((list) => {
      setProducts(list || []);
      const drafts = {};
      (list || []).forEach((p) => {
        (p.variants || []).forEach((v) => { drafts[v.id] = v.stock; });
      });
      setStockDrafts(drafts);
    }).catch(() => {});
  }

  function loadOrders(statusVal = orderStatusFilter) {
    const query = statusVal ? `?status=${encodeURIComponent(statusVal)}` : '';
    api.get(`/admin/orders${query}`).then((list) => {
      const sorted = [...(list || [])].sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt));
      setOrders(sorted);
      const notes = {};
      sorted.forEach((o) => { notes[o.orderNumber] = o.internalNotes || ''; });
      setNoteDrafts(notes);
    }).catch(() => {});
  }

  if (!isAdmin) {
    return (
      <main className="container" style={{ padding: '3rem 0' }}>
        <h1>Dashboard Access Required</h1>
        <p>Please sign in with a staff account to access the Dashboard.</p>
      </main>
    );
  }

  function selectTab(nextTab) {
    setMsg('');
    setErr('');
    setTab(nextTab);
    navigate(nextTab === 'overview' ? '/dashboard' : `/dashboard/${nextTab}`);
  }

  function resetStaffForm() {
    setEditingStaffId(null);
    setStaffForm({ name: '', email: '', phone: '', role: 'CATALOGUE_MANAGER', status: 'ACTIVE', password: '' });
  }

  function startEditStaff(staff) {
    setEditingStaffId(staff.id);
    setStaffForm({
      name: staff.name || '',
      email: staff.email || '',
      phone: staff.phone || '',
      role: staff.role || 'CATALOGUE_MANAGER',
      status: staff.status || 'ACTIVE',
      password: ''
    });
  }

  async function saveStaffUser(e) {
    e.preventDefault();
    setErr(''); setMsg('');
    try {
      if (editingStaffId) {
        const updated = await api.put(`/admin/staff/${editingStaffId}`, staffForm);
        setStaffUsers((prev) => prev.map((s) => (s.id === editingStaffId ? updated : s)));
        setMsg(`Staff user ${updated.name} updated.`);
      } else {
        const created = await api.post('/admin/staff', staffForm);
        setStaffUsers((prev) => [...prev, created]);
        setMsg(`Staff user ${created.name} created.`);
      }
      resetStaffForm();
      api.get('/admin/audit-logs').then(setAuditLogs).catch(() => {});
    } catch (error) {
      setErr(error.message || 'Failed to save staff user.');
    }
  }

  async function deleteStaffUser(staff) {
    if (!window.confirm(`Delete staff user ${staff.name} (${staff.email})?`)) return;
    setErr(''); setMsg('');
    try {
      await api.del(`/admin/staff/${staff.id}`);
      setStaffUsers((prev) => prev.filter((s) => s.id !== staff.id));
      if (editingStaffId === staff.id) resetStaffForm();
      setMsg(`Staff user ${staff.name} deleted.`);
      api.get('/admin/audit-logs').then(setAuditLogs).catch(() => {});
    } catch (error) {
      setErr(error.message || 'Failed to delete staff user.');
    }
  }

  async function handleSaveProduct(e) {
    e.preventDefault();
    setErr(''); setMsg('');
    if (!newProduct.categoryId) {
      setErr('Please select a Category.');
      return;
    }
    if (!newProduct.productType) {
      setErr('Please select a Product Type.');
      return;
    }
    if (!newProduct.fabric) {
      setErr('Please select a Fabric.');
      return;
    }
    try {
      const slug = editingProductId
        ? (newProduct.slug.trim() || newProduct.name.toLowerCase().replace(/[^a-z0-9]+/g, '-'))
        : newProduct.name.toLowerCase().replace(/[^a-z0-9]+/g, '-');
      const payload = {
        id: editingProductId || undefined,
        name: newProduct.name,
        slug,
        description: newProduct.description,
        productType: newProduct.productType,
        fabric: newProduct.fabric,
        occasion: newProduct.occasion || null,
        workType: newProduct.workType || null,
        basePrice: Number(newProduct.basePrice),
        mrp: Number(newProduct.mrp || newProduct.basePrice),
        gstRate: 5.0,
        status: 'PUBLISHED',
        media: formMedia.filter((m) => !m.id).map((m, idx) => ({
          url: m.url,
          mediaType: m.mediaType || 'IMAGE',
          altText: newProduct.name,
          sortOrder: idx + 1
        })),
        ...(editingProductId ? {} : {
          variants: [{
            sku: newProduct.sku || `AHN-${Date.now().toString().slice(-6)}`,
            size: newProduct.size,
            colour: newProduct.colour || 'Classic',
            price: Number(newProduct.basePrice),
            stock: Number(newProduct.stock || 0)
          }]
        })
      };
      await api.post(`/admin/products?categoryId=${newProduct.categoryId}`, payload);
      setMsg(editingProductId ? 'Product updated successfully.' : 'Product added and marked as Newly Added!');
      resetProductForm();
      loadProducts();
    } catch (error) {
      setErr(error.message);
    }
  }

  function resetProductForm() {
    setEditingProductId(null);
    setFormMedia([]);
    setNewProduct({
      name: '', slug: '', categoryId: '',
      productType: '', fabric: '', occasion: '', workType: '',
      basePrice: '', mrp: '', sku: '', colour: '', size: 'FREE_SIZE', stock: 10, description: ''
    });
  }

  function startEditProduct(p) {
    setEditingProductId(p.id);
    setFormMedia(p.media || []);
    setNewProduct({
      name: p.name || '',
      slug: p.slug || '',
      categoryId: p.category?.id ? String(p.category.id) : '',
      productType: p.productType || '',
      fabric: p.fabric || '',
      occasion: p.occasion || '',
      workType: p.workType || '',
      basePrice: p.basePrice ?? '',
      mrp: p.mrp ?? '',
      sku: '',
      colour: '',
      size: 'FREE_SIZE',
      stock: 10,
      description: p.description || ''
    });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  async function handleDeleteMediaItem(mediaItem, index) {
    setErr(''); setMsg('');
    try {
      if (mediaItem.id) {
        await api.del(`/admin/media/${mediaItem.id}`);
        loadProducts();
      }
      setFormMedia((prev) => prev.filter((_, idx) => idx !== index));
      setMsg('Media removed.');
    } catch (error) {
      setErr(error.message);
    }
  }

  async function handleStockSave(variantId) {
    setErr(''); setMsg('');
    try {
      await api.patch(`/admin/variants/${variantId}/stock`, { stock: Number(stockDrafts[variantId] ?? 0) });
      setMsg('Variant stock updated.');
      loadProducts();
    } catch (error) {
      setErr(error.message);
    }
  }

  async function handleFormMediaUpload(fileList) {
    const files = Array.from(fileList || []);
    if (files.length === 0) return;
    setErr(''); setMsg('');
    try {
      const added = [];
      for (const file of files) {
        const formData = new FormData();
        formData.append('file', file);
        const uploaded = await api.post('/admin/media/upload?folder=products', formData);
        const isVideo = file.type.startsWith('video/') || /\.(mp4|webm|mov)$/i.test(file.name);
        added.push({ url: uploaded.url, mediaType: isVideo ? 'VIDEO' : 'IMAGE' });
      }
      setFormMedia((prev) => [...prev, ...added]);
      setMsg('Media uploaded and ready to save with product.');
    } catch (error) {
      setErr(error.message);
    }
  }

  async function handleBulkCsvImport(file) {
    if (!file) return;
    setErr(''); setMsg('');
    try {
      const fd = new FormData();
      fd.append('file', file);
      const res = await api.post('/admin/products/import-csv', fd);
      setMsg(`Imported ${res.importedCount} product(s) from CSV.`);
      loadProducts();
    } catch (error) {
      setErr(error.message);
    }
  }

  async function handleDuplicateProduct(productId) {
    await api.post(`/admin/products/${productId}/duplicate`, {});
    loadProducts();
  }

  async function handleDeleteProduct(productId, productName) {
    if (!window.confirm(`Delete "${productName || 'this product'}"?`)) return;
    setErr(''); setMsg('');
    try {
      const res = await api.del(`/admin/products/${productId}`);
      setProducts((prev) => prev.filter((p) => p.id !== productId));
      if (editingProductId === productId) resetProductForm();
      setMsg(res?.message || 'Product deleted.');
    } catch (error) {
      setErr(error.message || 'Failed to delete product.');
    }
  }

  async function handleCreateCategory(e) {
    e.preventDefault();
    setErr(''); setMsg('');
    try {
      const slug = newCategory.slug.trim() || newCategory.name.toLowerCase().replace(/[^a-z0-9]+/g, '-');
      await api.post('/admin/categories', {
        name: newCategory.name,
        slug,
        parentId: newCategory.parentId ? Number(newCategory.parentId) : null,
        returnWindowDays: Number(newCategory.returnWindowDays || 7),
        active: true
      });
      setNewCategory({ name: '', slug: '', parentId: '', returnWindowDays: 7 });
      const cats = await api.get('/catalog/categories');
      setCategories([...(cats || [])].sort((a, b) => Number(b.id || 0) - Number(a.id || 0)));
      setMsg('Category saved.');
    } catch (error) {
      setErr(error.message);
    }
  }

  async function handleDeleteCategory(id, name) {
    if (!window.confirm(`Delete category "${name || 'this category'}"?`)) return;
    setErr(''); setMsg('');
    try {
      await api.del(`/admin/categories/${id}`);
      setCategories((prev) => prev.filter((c) => c.id !== id));
      setMsg('Category deleted.');
    } catch (error) {
      setErr(error.message || 'Failed to delete category.');
    }
  }

  async function updateOrderStatus(orderNumber, status) {
    setErr('');
    try {
      await api.patch(`/admin/orders/${orderNumber}/status`, {
        status,
        internalNotes: noteDrafts[orderNumber] || ''
      });
      loadOrders();
      if (status === 'RETURN_APPROVED') {
        api.get('/admin/returns').then((list) => setReturnsList(list || [])).catch(() => {});
      }
      setMsg(`Order ${orderNumber} updated.`);
    } catch (error) {
      setErr(error.message);
    }
  }

  async function downloadPdf(endpoint, filename) {
    const res = await api.get(endpoint);
    const blob = await res.blob();
    const a = document.createElement('a');
    a.href = URL.createObjectURL(blob);
    a.download = filename;
    a.click();
  }

  async function processReturn(returnId, status, refundMethod) {
    setErr(''); setMsg('');
    try {
      await api.patch(`/admin/returns/${returnId}`, { status, refundMethod });
      const updated = await api.get('/admin/returns');
      setReturnsList(updated || []);
      loadOrders();
      setMsg(`Return #${returnId} updated to ${formatReturnStatusLabel(status)}.`);
    } catch (error) {
      setErr(error.message || 'Failed to update return status.');
    }
  }

  async function toggleCustomerStatus(customer) {
    const next = customer.status === 'BLOCKED' ? 'ACTIVE' : 'BLOCKED';
    await api.patch(`/admin/customers/${customer.id}/status`, { status: next });
    const list = await api.get('/admin/customers');
    setCustomers(list || []);
  }

  async function saveCoupon(e) {
    e.preventDefault();
    setErr(''); setMsg('');
    const payload = {
      ...newCoupon,
      id: editingCouponId || undefined,
      usageLimit: newCoupon.usageLimit ? Number(newCoupon.usageLimit) : null,
      minOrderValue: Number(newCoupon.minOrderValue || 0)
    };
    const saved = await api.post('/admin/coupons', payload);
    setCoupons((prev) => editingCouponId ? prev.map((c) => (c.id === saved.id ? saved : c)) : [saved, ...prev]);
    setEditingCouponId(null);
    setNewCoupon({
      code: '', discountType: 'PERCENTAGE', discountValue: 10, minOrderValue: 1000, usageLimit: 100,
      validFrom: '2026-01-01T00:00:00', validUntil: '2027-12-31T23:59:59', active: true, displayOnStorefront: false
    });
    setMsg(editingCouponId ? 'Coupon updated.' : 'Coupon created.');
  }

  async function toggleCouponDisplay(coupon) {
    setErr(''); setMsg('');
    try {
      const updated = await api.patch(`/admin/coupons/${coupon.id}/display`, {
        displayOnStorefront: !coupon.displayOnStorefront
      });
      setCoupons((prev) => prev.map((c) => (c.id === coupon.id ? updated : c)));
      setMsg(updated.displayOnStorefront
        ? `Coupon ${updated.code} is now displayed on the storefront.`
        : `Coupon ${updated.code} hidden from storefront display.`);
    } catch (error) {
      setErr(error.message || 'Failed to update coupon display status.');
    }
  }

  async function deleteCoupon(id, code) {
    if (!window.confirm(`Delete coupon "${code || 'this coupon'}"?`)) return;
    setErr(''); setMsg('');
    try {
      await api.del(`/admin/coupons/${id}`);
      setCoupons((prev) => prev.filter((c) => c.id !== id));
      if (editingCouponId === id) {
        setEditingCouponId(null);
        setNewCoupon({
          code: '', discountType: 'PERCENTAGE', discountValue: 10, minOrderValue: 1000, usageLimit: 100,
          validFrom: '2026-01-01T00:00:00', validUntil: '2027-12-31T23:59:59', active: true
        });
      }
      setMsg('Coupon deleted.');
    } catch (error) {
      setErr(error.message || 'Failed to delete coupon.');
    }
  }

  async function handleCmsImageUpload(e) {
    const file = e.target.files?.[0];
    if (!file) return;
    setErr('');
    setMsg('');
    setCmsUploading(true);
    try {
      const formData = new FormData();
      formData.append('file', file);
      const uploaded = await api.post('/admin/media/upload?folder=cms', formData);
      setNewCms((prev) => ({ ...prev, imageUrl: uploaded.url }));
      setMsg('CMS image uploaded.');
    } catch (error) {
      setErr(error.message);
    } finally {
      setCmsUploading(false);
      e.target.value = '';
    }
  }

  async function saveCmsItem(e) {
    e.preventDefault();
    setErr('');
    setMsg('');
    if (newCms.placement === 'HERO_SLIDER' && !newCms.imageUrl?.trim()) {
      setErr('Please upload an image for the Hero Slider.');
      return;
    }
    const effectiveTitle = (newCms.title || '').trim() || (newCms.imageOnly ? 'Image Hero Slide' : '');
    const baseSlug = effectiveTitle.toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '') || 'cms-item';
    const trimmedSlug = newCms.slug?.trim();
    const slug = trimmedSlug || (editingCmsId || newCms.placement === 'STATIC_PAGE' ? baseSlug : `${baseSlug}-${Date.now()}`);
    const isImageOnlyHero = newCms.placement === 'HERO_SLIDER' && Boolean(newCms.imageOnly);
    const linkUrl = isImageOnlyHero ? '' : (newCms.linkUrl?.trim() || '/shop');
    try {
      const saved = await api.post('/admin/cms', {
        ...newCms,
        id: editingCmsId || undefined,
        title: effectiveTitle,
        slug,
        linkUrl,
        imageUrl: newCms.imageUrl?.trim() || null,
        imageOnly: isImageOnlyHero,
        content: isImageOnlyHero ? '' : newCms.content,
        themeColor: newCms.themeColor || '#5e1322',
        badgeText: isImageOnlyHero ? null : (newCms.badgeText?.trim() || null),
        sortOrder: editingCmsId ? newCms.sortOrder : undefined
      });
      setCmsItems((prev) => editingCmsId ? prev.map((i) => (i.id === saved.id ? saved : i)) : [saved, ...prev]);
      setEditingCmsId(null);
      setNewCms({ title: '', slug: '', placement: 'HERO_SLIDER', content: '', imageUrl: '', linkUrl: '', themeColor: '#5e1322', badgeText: '', imageOnly: false, status: 'PUBLISHED' });
      setMsg(editingCmsId ? 'CMS content updated.' : 'CMS content saved.');
      window.dispatchEvent(new Event('ahaan-cms-updated'));
    } catch (error) {
      setErr(error.message);
    }
  }

  async function reassignCmsPlacement(item, nextPlacement) {
    const saved = await api.post('/admin/cms', { ...item, placement: nextPlacement });
    setCmsItems((prev) => prev.map((i) => (i.id === saved.id ? saved : i)));
    setMsg(`Reassigned "${item.title}" to ${nextPlacement}.`);
    window.dispatchEvent(new Event('ahaan-cms-updated'));
  }

  async function deleteCmsItem(id, title) {
    if (!window.confirm(`Delete CMS item "${title || 'this item'}"?`)) return;
    setErr(''); setMsg('');
    try {
      await api.del(`/admin/cms/${id}`);
      setCmsItems((prev) => prev.filter((i) => i.id !== id));
      if (editingCmsId === id) {
        setEditingCmsId(null);
        setNewCms({ title: '', slug: '', placement: 'HERO_SLIDER', content: '', imageUrl: '', linkUrl: '', themeColor: '#5e1322', badgeText: '', imageOnly: false, status: 'PUBLISHED' });
      }
      setMsg('CMS item deleted.');
      window.dispatchEvent(new Event('ahaan-cms-updated'));
    } catch (error) {
      setErr(error.message || 'Failed to delete CMS item.');
    }
  }

  async function updateSupportTicket(ticketId, status) {
    const saved = await api.patch(`/admin/support/tickets/${ticketId}`, {
      status,
      adminReply: ticketReplies[ticketId] || ''
    });
    setSupportTickets((prev) => prev.map((t) => (t.id === ticketId ? saved : t)));
    setMsg(`Ticket ${saved.ticketNumber} updated.`);
  }

  async function handleStaffChangePassword(e) {
    e.preventDefault();
    setErr(''); setMsg('');
    if (staffPwd.newPassword !== staffPwd.confirmPassword) {
      setErr('New password and confirmation do not match.');
      return;
    }
    try {
      await api.post('/user/change-password', {
        currentPassword: staffPwd.currentPassword,
        newPassword: staffPwd.newPassword
      });
      setStaffPwd({ currentPassword: '', newPassword: '', confirmPassword: '' });
      setMsg('Password changed successfully.');
    } catch (error) {
      setErr(error.message);
    }
  }

  async function loadReport(e) {
    e.preventDefault();
    setErr(''); setMsg('');
    if (!reportFrom || !reportTo) {
      setErr('Please select both From and To dates before generating a report.');
      return;
    }
    if (reportFrom > reportTo) {
      setErr('From date cannot be after To date.');
      return;
    }
    try {
      const params = new URLSearchParams({ from: reportFrom, to: reportTo });
      const data = await api.get(`/admin/reports/${reportType}?${params.toString()}`);
      setReportData(data);
    } catch (error) {
      setErr(error.message || 'Failed to generate report.');
    }
  }

  function handleExportSalesCsv() {
    setErr(''); setMsg('');
    if (!reportFrom || !reportTo) {
      setErr('Please select both From and To dates before exporting the sales report.');
      return;
    }
    if (reportFrom > reportTo) {
      setErr('From date cannot be after To date.');
      return;
    }
    exportCsv(`/admin/reports/sales/export?from=${reportFrom}&to=${reportTo}`, 'ahaan-collection-sales-report.csv');
  }

  async function exportCsv(endpoint, filename) {
    const res = await api.get(endpoint);
    const text = await res.text();
    const blob = new Blob([text], { type: 'text/csv' });
    const a = document.createElement('a');
    a.href = URL.createObjectURL(blob);
    a.download = filename;
    a.click();
  }

  const todayStr = new Date().toISOString().slice(0, 10);
  const filteredOrders = orders.filter((o) => {
    const matchesSearch = !orderSearch.trim() || o.orderNumber.toLowerCase().includes(orderSearch.trim().toLowerCase());
    const matchesQuick = orderQuickMode === 'TODAY'
      ? String(o.createdAt || '').startsWith(todayStr)
      : orderQuickMode === 'PENDING'
        ? ['CONFIRMED', 'PACKED'].includes(o.status)
        : true;
    return matchesSearch && matchesQuick;
  });

  const deliveredOrders = orders
    .filter((o) =>
      ['DELIVERED', 'PARTIALLY_RETURNED', 'RETURN_REQUESTED', 'RETURNED_APPROVED', 'RETURNED', 'REFUNDED'].includes(o.status) &&
      (o.deliveredAt || ['DELIVERED', 'PARTIALLY_RETURNED', 'RETURNED_APPROVED', 'RETURNED', 'REFUNDED'].includes(o.status))
    )
    .sort((a, b) => {
      const da = String(a.deliveredAt || a.updatedAt || a.createdAt || '');
      const db = String(b.deliveredAt || b.updatedAt || b.createdAt || '');
      if (db !== da) return db.localeCompare(da);
      return Number(b.id || 0) - Number(a.id || 0);
    });

  const pendingReturnsCount = returnsList.filter(
    (r) => r.status === 'PENDING' || r.status === 'REQUESTED'
  ).length;

  function getItemReturnBadge(item) {
    const rs = item?.returnStatus;
    if (rs === 'PENDING' || rs === 'REQUESTED') {
      return { label: 'Return Requested', bg: '#fff7ed', color: '#c2410c' };
    }
    if (rs === 'APPROVED') {
      return { label: 'Return Approved', bg: '#ecfdf3', color: '#15803d' };
    }
    if (rs === 'APPROVED_REFUNDED_TO_SOURCE') {
      return { label: 'Returned · Refunded to Source', bg: '#fef3f2', color: '#b91c1c' };
    }
    if (rs === 'APPROVED_REFUNDED_TO_STORE_CREDIT') {
      return { label: 'Returned · Store Credit', bg: '#fef3f2', color: '#b91c1c' };
    }
    if (rs === 'REFUNDED') {
      return { label: 'Returned', bg: '#fef3f2', color: '#b91c1c' };
    }
    if (rs === 'REJECTED') {
      return { label: 'Return Rejected · Delivered', bg: '#f3f4f6', color: '#4b5563' };
    }
    return { label: 'Delivered', bg: '#ecfdf3', color: '#15803d' };
  }

  return (
    <main className="container" style={{ marginTop: '1.5rem' }}>
      <div className={styles.dashboardLayout}>
        <DashboardSidebar
          user={user}
          activeTab={tab}
          onSelectTab={selectTab}
          onLogout={() => { logout(); navigate('/'); }}
        />

        <div style={{ minWidth: 0 }}>
          <div className={styles.header}>
            <div>
              <h1 style={{ margin: 0 }}>Dashboard — {DASHBOARD_MENU_ITEMS.find((i) => i.id === tab)?.label || 'Overview'}</h1>
              <span style={{ fontSize: '0.88rem', color: 'var(--color-text-muted)' }}>
                Signed in as {user?.name} ({role.replaceAll('_', ' ')})
              </span>
            </div>
          </div>

          {msg && (
            <div className="alert alert-success" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: '0.75rem' }}>
              <span>{msg}</span>
              <button type="button" className="btn btn-ghost" style={{ padding: '0.15rem 0.5rem', fontSize: '1rem', lineHeight: 1 }} onClick={() => setMsg('')} aria-label="Dismiss message">&times;</button>
            </div>
          )}
          {err && (
            <div className="alert alert-error" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: '0.75rem' }}>
              <span>{err}</span>
              <button type="button" className="btn btn-ghost" style={{ padding: '0.15rem 0.5rem', fontSize: '1rem', lineHeight: 1 }} onClick={() => setErr('')} aria-label="Dismiss error">&times;</button>
            </div>
          )}

          {tab === 'overview' && metrics && (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
              <div className={styles.metricsGrid}>
                <div className={`card ${styles.metricCard}`}>
                  <div className={styles.metricLabel}>Today&apos;s Sales</div>
                  <div className={styles.metricValue}>₹{Number(metrics.todaySales || 0).toLocaleString('en-IN')}</div>
                </div>
                <button
                  type="button"
                  className={`card ${styles.metricCard}`}
                  style={{ textAlign: 'left', cursor: TAB_ACCESS.orders.includes(role) ? 'pointer' : 'default' }}
                  aria-label="Today's Orders"
                  title={TAB_ACCESS.orders.includes(role) ? "View Today's Orders" : undefined}
                  onClick={() => {
                    if (TAB_ACCESS.orders.includes(role)) {
                      setOrderQuickMode('TODAY');
                      selectTab('orders');
                    }
                  }}
                >
                  <div className={styles.metricLabel}>Today&apos;s Orders</div>
                  <div className={styles.metricValue}>{metrics.todayOrdersCount}</div>
                </button>
                <button
                  type="button"
                  className={`card ${styles.metricCard}`}
                  style={{ textAlign: 'left', cursor: TAB_ACCESS.orders.includes(role) ? 'pointer' : 'default' }}
                  aria-label="Pending Shipments"
                  title={TAB_ACCESS.orders.includes(role) ? 'View Pending Shipments' : undefined}
                  onClick={() => {
                    if (TAB_ACCESS.orders.includes(role)) {
                      setOrderQuickMode('PENDING');
                      selectTab('orders');
                    }
                  }}
                >
                  <div className={styles.metricLabel}>Pending Shipments</div>
                  <div className={styles.metricValue}>{metrics.pendingShipments}</div>
                </button>
                <div className={`card ${styles.metricCard}`}>
                  <div className={styles.metricLabel}>Low Stock SKUs</div>
                  <div className={styles.metricValue} style={{ color: 'var(--color-warning)' }}>{metrics.lowStockAlerts?.length || 0}</div>
                </div>
                <button
                  type="button"
                  className={`card ${styles.metricCard}`}
                  style={{ textAlign: 'left', cursor: TAB_ACCESS.returns.includes(role) ? 'pointer' : 'default' }}
                  aria-label="Today's Return Amount"
                  title={TAB_ACCESS.returns.includes(role) ? 'View Returns & Refunds' : undefined}
                  onClick={() => {
                    if (TAB_ACCESS.returns.includes(role)) selectTab('returns');
                  }}
                >
                  <div className={styles.metricLabel}>Today&apos;s Return Amount</div>
                  <div className={styles.metricValue} style={{ color: Number(metrics.todayReturnAmount || 0) > 0 ? 'var(--color-danger)' : 'var(--color-text)' }}>
                    ₹{Number(metrics.todayReturnAmount || 0).toLocaleString('en-IN')}
                  </div>
                </button>
                {TAB_ACCESS.returns.includes(role) && (
                  <button
                    type="button"
                    className={`card ${styles.metricCard}`}
                    style={{ textAlign: 'left', cursor: 'pointer' }}
                    aria-label="Pending Item Returns"
                    title="View Pending Item Returns"
                    onClick={() => selectTab('returns')}
                  >
                    <div className={styles.metricLabel}>Pending Item Returns</div>
                    <div className={styles.metricValue} style={{ color: pendingReturnsCount > 0 ? '#c2410c' : 'var(--color-success)' }}>
                      {pendingReturnsCount}
                    </div>
                  </button>
                )}
              </div>

              <div className={styles.splitGrid}>
                <div className="card" style={{ padding: '1.25rem' }}>
                  <h2 style={{ marginTop: 0 }}>7-Day Revenue Trend (Newest First)</h2>
                  <table className={styles.table}>
                    <thead><tr><th>Date</th><th>Orders</th><th>Revenue</th></tr></thead>
                    <tbody>
                      {(metrics.revenueTrend || []).map((row) => (
                        <tr key={row.date}>
                          <td>{row.date}</td>
                          <td>{row.orders}</td>
                          <td>₹{Number(row.revenue || 0).toLocaleString('en-IN')}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>

                <div className="card" style={{ padding: '1.25rem' }}>
                  <h2 style={{ marginTop: 0 }}>Low-Stock Alerts &amp; Top Products</h2>
                  {(metrics.lowStockAlerts || []).length === 0 ? (
                    <p style={{ color: 'var(--color-text-muted)' }}>All variants are adequately stocked.</p>
                  ) : (
                    <ul style={{ paddingLeft: '1.1rem', marginTop: 0 }}>
                      {metrics.lowStockAlerts.map((v) => (
                        <li key={v.id} style={{ color: 'var(--color-warning)', fontSize: '0.9rem' }}>
                          {v.sku} ({v.colour}) — {v.availableStock} left
                        </li>
                      ))}
                    </ul>
                  )}
                  <h3>Top Products</h3>
                  <ul style={{ paddingLeft: '1.1rem', margin: 0 }}>
                    {(metrics.topProducts || []).map((p) => (
                      <li key={p.id} style={{ fontSize: '0.9rem' }}>{p.name} (₹{Number(p.basePrice).toLocaleString('en-IN')})</li>
                    ))}
                  </ul>
                </div>
              </div>
            </div>
          )}

          {tab === 'products' && TAB_ACCESS.products.includes(role) && (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
              <form onSubmit={handleSaveProduct} className="card" style={{ padding: '1.25rem' }}>
                <h2>{editingProductId ? 'Edit Product' : 'Add New Product'}</h2>
                <div className={styles.splitGrid}>
                  <div className="form-group">
                    <label>Product Name</label>
                    <input className="input" value={newProduct.name} onChange={(e) => setNewProduct({ ...newProduct, name: e.target.value })} required />
                  </div>
                  <div className="form-group">
                    <label>Category</label>
                    <SearchableSelect
                      ariaLabel="Category"
                      required
                      placeholder="Search or select category..."
                      options={categories.map((c) => ({ value: String(c.id), label: c.name }))}
                      value={newProduct.categoryId}
                      onChange={(val) => setNewProduct({ ...newProduct, categoryId: val })}
                    />
                  </div>
                  <div className="form-group">
                    <label>Type</label>
                    <SearchableSelect
                      ariaLabel="Product Type"
                      required
                      placeholder="Select or type..."
                      options={PRODUCT_TYPE_OPTIONS}
                      value={newProduct.productType}
                      onChange={(val) => setNewProduct({ ...newProduct, productType: val })}
                    />
                  </div>
                  <div className="form-group">
                    <label>Fabric</label>
                    <SearchableSelect
                      ariaLabel="Fabric"
                      required
                      placeholder="Select or type..."
                      options={
                        newProduct.fabric && !FABRIC_OPTIONS.includes(newProduct.fabric)
                          ? [newProduct.fabric, ...FABRIC_OPTIONS]
                          : FABRIC_OPTIONS
                      }
                      value={newProduct.fabric}
                      onChange={(val) => setNewProduct({ ...newProduct, fabric: val })}
                    />
                  </div>
                  <div className="form-group">
                    <label>Occasion</label>
                    <SearchableSelect
                      ariaLabel="Occasion"
                      allowClear
                      placeholder="Select or type..."
                      options={
                        newProduct.occasion && !OCCASION_OPTIONS.includes(newProduct.occasion)
                          ? [newProduct.occasion, ...OCCASION_OPTIONS]
                          : OCCASION_OPTIONS
                      }
                      value={newProduct.occasion}
                      onChange={(val) => setNewProduct({ ...newProduct, occasion: val })}
                    />
                  </div>
                  <div className="form-group">
                    <label>Weave / Work</label>
                    <SearchableSelect
                      ariaLabel="Weave or Work"
                      allowClear
                      placeholder="Select or type..."
                      options={
                        newProduct.workType && !WORK_TYPE_OPTIONS.includes(newProduct.workType)
                          ? [newProduct.workType, ...WORK_TYPE_OPTIONS]
                          : WORK_TYPE_OPTIONS
                      }
                      value={newProduct.workType}
                      onChange={(val) => setNewProduct({ ...newProduct, workType: val })}
                    />
                  </div>
                  <div className="form-group">
                    <label>Selling Price (₹ · incl. 5% GST)</label>
                    <input type="number" className="input" value={newProduct.basePrice} onChange={(e) => setNewProduct({ ...newProduct, basePrice: e.target.value })} required />
                  </div>
                  <div className="form-group">
                    <label>MRP (₹)</label>
                    <input type="number" className="input" value={newProduct.mrp} onChange={(e) => setNewProduct({ ...newProduct, mrp: e.target.value })} />
                  </div>
                  {!editingProductId && (
                    <>
                      <div className="form-group">
                        <label>Variant SKU</label>
                        <input className="input" value={newProduct.sku} onChange={(e) => setNewProduct({ ...newProduct, sku: e.target.value })} placeholder="Auto-generated if blank" />
                      </div>
                      <div className="form-group">
                        <label>Colour &amp; Initial Stock</label>
                        <div style={{ display: 'flex', gap: '0.5rem' }}>
                          <input className="input" placeholder="Colour" value={newProduct.colour} onChange={(e) => setNewProduct({ ...newProduct, colour: e.target.value })} />
                          <input type="number" className="input" style={{ width: '90px' }} value={newProduct.stock} onChange={(e) => setNewProduct({ ...newProduct, stock: e.target.value })} />
                        </div>
                      </div>
                    </>
                  )}
                  <div className="form-group">
                    <label>Upload Product Photos and Video</label>
                    <input type="file" accept="image/*,video/*" multiple onChange={(e) => handleFormMediaUpload(e.target.files)} />
                    {formMedia.length > 0 && (
                      <div className={styles.thumbGrid} style={{ marginTop: '0.5rem' }}>
                        {formMedia.map((m, idx) => (
                          <div key={m.id || idx} style={{ position: 'relative' }}>
                            {m.mediaType === 'VIDEO' ? (
                              <video src={resolveMediaUrl(m.url, '')} className={styles.thumb} muted />
                            ) : (
                              <img
                                src={resolveMediaUrl(m.url)}
                                alt="Uploaded preview"
                                className={styles.thumb}
                                onError={(e) => { e.currentTarget.onerror = null; e.currentTarget.src = defaultSareeImg; }}
                              />
                            )}
                            <button
                              type="button"
                              aria-label="Delete media"
                              onClick={() => handleDeleteMediaItem(m, idx)}
                              style={{
                                position: 'absolute', top: -6, right: -6, width: 18, height: 18,
                                borderRadius: '50%', border: 'none', background: 'var(--color-danger)',
                                color: '#fff', fontSize: '0.75rem', cursor: 'pointer', lineHeight: 1
                              }}
                            >
                              &times;
                            </button>
                          </div>
                        ))}
                      </div>
                    )}
                  </div>
                </div>
                <div style={{ display: 'flex', gap: '0.5rem' }}>
                  <button type="submit" className="btn btn-primary">{editingProductId ? 'Save Changes' : 'Add Product'}</button>
                  {editingProductId && (
                    <button type="button" className="btn btn-ghost" onClick={resetProductForm}>Cancel</button>
                  )}
                </div>
              </form>

              <div className={`card ${styles.tableWrap}`}>
                <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: '0.75rem', marginBottom: '1rem', alignItems: 'center' }}>
                  <h2 style={{ margin: 0 }}>Catalogue ({products.length})</h2>
                  <div style={{ display: 'flex', gap: '0.6rem', alignItems: 'center', flexWrap: 'wrap' }}>
                    <label className="btn btn-ghost" style={{ cursor: 'pointer', fontSize: '0.85rem' }}>
                      Import CSV
                      <input type="file" accept=".csv" style={{ display: 'none' }} onChange={(e) => handleBulkCsvImport(e.target.files?.[0])} />
                    </label>
                    <button type="button" className="btn btn-outline" onClick={() => exportCsv('/admin/products/export-csv', 'ahaan-collection-products.csv')}>Export CSV</button>
                  </div>
                </div>
                <table className={styles.table}>
                  <thead>
                    <tr>
                      <th>Product</th>
                      <th>Variants &amp; Stock</th>
                      <th>Media Uploaded</th>
                      <th>Status</th>
                      <th>Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {products.map((p) => (
                      <tr key={p.id}>
                        <td>
                          <strong>{p.name}</strong>
                          {p.newlyAdded && <span className="badge" style={{ marginLeft: '0.4rem', background: 'var(--color-success)', color: '#fff' }}>Newly Added</span>}
                          <div style={{ fontSize: '0.8rem', color: 'var(--color-text-muted)' }}>
                            {p.productType} · {p.fabric} · ₹{Number(p.basePrice).toLocaleString('en-IN')}
                          </div>
                        </td>
                        <td>
                          {(p.variants || []).map((v) => (
                            <div key={v.id} className={styles.stockRow}>
                              <span>{v.sku} ({v.colour}):</span>
                              <input
                                type="number"
                                className={styles.stockInput}
                                value={stockDrafts[v.id] ?? v.stock}
                                onChange={(e) => setStockDrafts({ ...stockDrafts, [v.id]: e.target.value })}
                              />
                              <button type="button" className="btn btn-ghost" style={{ padding: '0.2rem 0.5rem', fontSize: '0.75rem' }} onClick={() => handleStockSave(v.id)}>
                                Save
                              </button>
                            </div>
                          ))}
                        </td>
                        <td>
                          {p.media?.length > 0 ? (
                            <div className={styles.thumbGrid}>
                              {p.media.map((m, idx) => (
                                m.mediaType === 'VIDEO' ? (
                                  <span key={m.id || idx} className="badge">â–¶ Video</span>
                                ) : (
                                  <img
                                    key={m.id || idx}
                                    src={resolveMediaUrl(m.url)}
                                    alt={m.altText || p.name}
                                    className={styles.thumb}
                                    onError={(e) => { e.currentTarget.onerror = null; e.currentTarget.src = defaultSareeImg; }}
                                  />
                                )
                              ))}
                            </div>
                          ) : (
                            <span style={{ fontSize: '0.78rem', color: 'var(--color-text-muted)' }}>No media</span>
                          )}
                        </td>
                        <td><span className="badge">{p.status}</span></td>
                        <td>
                          <div className={styles.actionsCell}>
                            <button type="button" className="btn btn-ghost" style={{ padding: '0.25rem 0.5rem', fontSize: '0.75rem' }} onClick={() => startEditProduct(p)}>Edit</button>
                            <button type="button" className="btn btn-ghost" style={{ padding: '0.25rem 0.5rem', fontSize: '0.75rem' }} onClick={() => handleDuplicateProduct(p.id)}>Duplicate</button>
                            <button type="button" className="btn btn-ghost" style={{ padding: '0.25rem 0.5rem', fontSize: '0.75rem', color: 'var(--color-danger)' }} onClick={() => handleDeleteProduct(p.id, p.name)}>Delete</button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {tab === 'categories' && TAB_ACCESS.categories.includes(role) && (
            <div className={styles.splitGrid}>
              <form onSubmit={handleCreateCategory} className="card" style={{ padding: '1.25rem' }}>
                <h2>Add Category</h2>
                <div className="form-group"><label>Name</label><input className="input" value={newCategory.name} onChange={(e) => setNewCategory({ ...newCategory, name: e.target.value })} required /></div>
                <div className="form-group">
                  <label>Parent Category (optional)</label>
                  <select className="select" value={newCategory.parentId} onChange={(e) => setNewCategory({ ...newCategory, parentId: e.target.value })}>
                    <option value="">Top-Level Category</option>
                    {categories.filter((c) => !c.parentId).map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
                  </select>
                </div>
                <div className="form-group"><label>Return Window (Days)</label><input type="number" className="input" value={newCategory.returnWindowDays} onChange={(e) => setNewCategory({ ...newCategory, returnWindowDays: e.target.value })} /></div>
                <button type="submit" className="btn btn-primary">Save Category</button>
              </form>

              <div className="card" style={{ padding: '1.25rem' }}>
                <h2>Categories ({categories.length})</h2>
                {categories.map((c) => (
                  <div key={c.id} style={{ display: 'flex', justifyContent: 'space-between', padding: '0.45rem 0', borderBottom: '1px solid var(--color-border)' }}>
                    <span>{c.name} <small style={{ color: 'var(--color-text-muted)' }}>({c.slug})</small></span>
                    <button type="button" className="btn btn-ghost" style={{ padding: '0.2rem 0.5rem', fontSize: '0.75rem', color: 'var(--color-danger)' }} onClick={() => handleDeleteCategory(c.id, c.name)}>Delete</button>
                  </div>
                ))}
              </div>
            </div>
          )}

          {tab === 'inventory' && TAB_ACCESS.inventory.includes(role) && (
            <div className={`card ${styles.tableWrap}`}>
              <h2 style={{ marginTop: 0 }}>Inventory &amp; Stock Levels</h2>
              <table className={styles.table}>
                <thead><tr><th>Photo</th><th>Product</th><th>SKU</th><th>Variant</th><th>Reserved</th><th>Stock</th><th>Update</th></tr></thead>
                <tbody>
                  {products.flatMap((p) => {
                    const rawThumb = p.media?.find((m) => m.mediaType === 'IMAGE')?.url;
                    const thumb = resolveMediaUrl(rawThumb);
                    return (p.variants || []).map((v) => (
                      <tr key={v.id}>
                        <td>
                          <img
                            src={thumb}
                            alt={p.name}
                            className={styles.thumb}
                            onError={(e) => { e.currentTarget.onerror = null; e.currentTarget.src = defaultSareeImg; }}
                          />
                        </td>
                        <td>{p.name}</td>
                        <td><strong>{v.sku}</strong></td>
                        <td>{v.colour} · {v.size}</td>
                        <td>{v.reservedStock}</td>
                        <td>
                          <input
                            type="number"
                            className={styles.stockInput}
                            value={stockDrafts[v.id] ?? v.stock}
                            onChange={(e) => setStockDrafts({ ...stockDrafts, [v.id]: e.target.value })}
                          />
                        </td>
                        <td>
                          <button type="button" className="btn btn-outline" style={{ padding: '0.25rem 0.65rem', fontSize: '0.8rem' }} onClick={() => handleStockSave(v.id)}>
                            Update Stock
                          </button>
                        </td>
                      </tr>
                    ));
                  })}
                </tbody>
              </table>
            </div>
          )}

          {tab === 'orders' && TAB_ACCESS.orders.includes(role) && (
            <div className={`card ${styles.tableWrap}`}>
              <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: '0.75rem', marginBottom: '1rem' }}>
                <h2 style={{ margin: 0 }}>
                  Orders ({filteredOrders.length}) {orderQuickMode !== 'ALL' ? `— ${orderQuickMode}` : ''}
                </h2>
                <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
                  {orderQuickMode !== 'ALL' && (
                    <button type="button" className="btn btn-ghost" onClick={() => setOrderQuickMode('ALL')}>Show All</button>
                  )}
                  <input className="input" style={{ width: '190px' }} placeholder="Search Order #" value={orderSearch} onChange={(e) => setOrderSearch(e.target.value)} />
                  <select className="select" style={{ width: '160px' }} value={orderStatusFilter} onChange={(e) => { setOrderStatusFilter(e.target.value); loadOrders(e.target.value); }}>
                    <option value="">All Statuses</option>
                    {['PLACED', 'CONFIRMED', 'PACKED', 'SHIPPED', 'OUT_FOR_DELIVERY', 'DELIVERED', 'PARTIALLY_RETURNED', 'PAYMENT_FAILED', 'CANCELLED', 'RETURN_REQUESTED', 'RETURNED', 'REFUNDED'].map((s) => (
                      <option key={s} value={s}>{s.replaceAll('_', ' ')}</option>
                    ))}
                  </select>
                </div>
              </div>
              <table className={styles.table}>
                <thead>
                  <tr>
                    <th>Date &amp; Order #</th>
                    <th>Total</th>
                    <th>Status &amp; Internal Notes</th>
                    <th>Documents</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredOrders.map((o) => {
                    const lockedByCustomer = o.status === 'CANCELLED' && o.cancelledBy === 'CUSTOMER';
                    const isPaymentFailedOrPending = o.paymentStatus === 'FAILED'
                      || o.status === 'PAYMENT_FAILED'
                      || (o.status === 'CANCELLED' && o.cancelledBy === 'PAYMENT_FAILED')
                      || (o.paymentStatus === 'PENDING' && o.paymentMethod !== 'COD' && o.status === 'PLACED');
                    const isCancelledLocked = o.status === 'CANCELLED' || isPaymentFailedOrPending;
                    const isPartiallyReturned = o.status === 'PARTIALLY_RETURNED';
                    const isRefunded = !isPartiallyReturned && o.status === 'REFUNDED';
                    const isReturned = !isPartiallyReturned && !isRefunded && (o.status === 'RETURNED' || o.status === 'RETURNED_APPROVED');
                    const isReturnRequested = !isPartiallyReturned && !isRefunded && !isReturned && o.status === 'RETURN_REQUESTED';
                    const isDeliveredLocked = o.status === 'DELIVERED';
                    const isFulfillmentLocked = isCancelledLocked || isPartiallyReturned || isRefunded || isReturned || isReturnRequested;
                    const showItemReturnBadges = ['DELIVERED', 'PARTIALLY_RETURNED', 'RETURN_REQUESTED', 'RETURNED_APPROVED', 'RETURNED', 'REFUNDED'].includes(o.status);
                    return (
                      <tr key={o.id}>
                        <td>
                          <div style={{ fontSize: '0.78rem', color: 'var(--color-text-muted)' }}>{String(o.createdAt || '').slice(0, 10)}</div>
                          <strong>{o.orderNumber}</strong>
                          <div style={{ fontSize: '0.78rem', color: 'var(--color-text-muted)' }}>{o.paymentMethod} ({o.paymentStatus})</div>
                          {(o.items || []).length > 0 && (
                            <div style={{ marginTop: '0.45rem', display: 'flex', flexDirection: 'column', gap: '0.28rem' }}>
                              {o.items.map((item) => {
                                const badge = showItemReturnBadges ? getItemReturnBadge(item) : null;
                                return (
                                  <div key={item.id} style={{ fontSize: '0.78rem', display: 'flex', alignItems: 'center', gap: '0.35rem', flexWrap: 'wrap' }}>
                                    <span>• {item.quantity}x {item.productName} ({item.sku})</span>
                                    {badge && (
                                      <span className="badge" style={{ background: badge.bg, color: badge.color, fontSize: '0.68rem', padding: '0.1rem 0.4rem' }}>
                                        {badge.label}
                                      </span>
                                    )}
                                    {item.returnStatus === 'PENDING' && item.returnId && (
                                      <button
                                        type="button"
                                        className="btn btn-primary"
                                        style={{ padding: '0.1rem 0.45rem', fontSize: '0.68rem' }}
                                        onClick={() => processReturn(item.returnId, 'APPROVED')}
                                      >
                                        Approve Item Return
                                      </button>
                                    )}
                                  </div>
                                );
                              })}
                            </div>
                          )}
                        </td>
                        <td>
                          <div>₹{Number(o.totalAmount).toLocaleString('en-IN')}</div>
                          {Number(o.totalRefundedAmount ?? o.refundedAmount ?? 0) > 0 && (
                            <div style={{ fontSize: '0.75rem', color: 'var(--color-danger)' }}>
                              Refunded: ₹{Number(o.totalRefundedAmount ?? o.refundedAmount).toLocaleString('en-IN')}
                            </div>
                          )}
                        </td>
                        <td>
                          {lockedByCustomer ? (
                            <span className="badge" style={{ background: '#fef3f2', color: 'var(--color-danger)' }}>
                              Cancelled by Customer (Locked)
                            </span>
                          ) : isPaymentFailedOrPending ? (
                            <span className="badge" style={{ background: '#fef3f2', color: 'var(--color-danger)' }}>
                              Cancelled — Payment Failed (Locked)
                            </span>
                          ) : isCancelledLocked ? (
                            <span className="badge" style={{ background: '#fef3f2', color: 'var(--color-danger)' }}>
                              Cancelled (Locked)
                            </span>
                          ) : isPartiallyReturned ? (
                            <span className="badge" style={{ background: '#fff7ed', color: '#c2410c' }}>
                              Delivered (Partial Return)
                            </span>
                          ) : isRefunded ? (
                            <span className="badge" style={{ background: '#fef3f2', color: 'var(--color-danger)' }}>
                              {o.returnStatus ? formatReturnStatusLabel(o.returnStatus) : 'Refunded'}
                            </span>
                          ) : isReturned ? (
                            <span className="badge" style={{ background: '#ecfdf3', color: 'var(--color-success)' }}>
                              Returned
                            </span>
                          ) : isReturnRequested ? (
                            <div style={{ display: 'flex', gap: '0.4rem', alignItems: 'center', flexWrap: 'wrap' }}>
                              <span className="badge" style={{ background: '#fff7ed', color: '#c2410c' }}>
                                Return Requested
                              </span>
                              <button type="button" className="btn btn-primary" style={{ padding: '0.2rem 0.55rem', fontSize: '0.75rem' }} onClick={() => updateOrderStatus(o.orderNumber, 'RETURN_APPROVED')}>
                                Approve Return
                              </button>
                            </div>
                          ) : isDeliveredLocked ? (
                            <span className="badge" style={{ background: '#ecfdf3', color: 'var(--color-success)' }}>
                              Delivered
                            </span>
                          ) : (
                            <>
                              <select className="select" value={o.status} onChange={(e) => updateOrderStatus(o.orderNumber, e.target.value)}>
                                {['PLACED', 'CONFIRMED', 'PACKED', 'SHIPPED', 'OUT_FOR_DELIVERY', 'DELIVERED', 'CANCELLED'].map((s) => (
                                  <option key={s} value={s}>{s}</option>
                                ))}
                              </select>
                              <input
                                className="input"
                                style={{ marginTop: '0.35rem', fontSize: '0.8rem' }}
                                placeholder="Internal note..."
                                value={noteDrafts[o.orderNumber] || ''}
                                onChange={(e) => setNoteDrafts({ ...noteDrafts, [o.orderNumber]: e.target.value })}
                                onBlur={() => updateOrderStatus(o.orderNumber, o.status)}
                              />
                            </>
                          )}
                          {isFulfillmentLocked || isDeliveredLocked ? (
                            o.internalNotes ? (
                              <div style={{ marginTop: '0.35rem', fontSize: '0.78rem', color: 'var(--color-text-muted)' }}>
                                Note: {o.internalNotes}
                              </div>
                            ) : null
                          ) : null}
                        </td>
                        <td>
                          {isCancelledLocked ? (
                            <span style={{ fontSize: '0.8rem', color: 'var(--color-text-muted)' }}>No actions (Cancelled)</span>
                          ) : isFulfillmentLocked ? (
                            <div className={styles.actionsCell}>
                              <button type="button" className="btn btn-ghost" style={{ padding: '0.25rem 0.5rem', fontSize: '0.75rem' }} onClick={() => downloadPdf(`/orders/${o.orderNumber}/invoice`, `invoice-${o.orderNumber}.pdf`)}>Invoice</button>
                            </div>
                          ) : (
                            <div className={styles.actionsCell}>
                              <button type="button" className="btn btn-ghost" style={{ padding: '0.25rem 0.5rem', fontSize: '0.75rem' }} onClick={() => downloadPdf(`/orders/${o.orderNumber}/invoice`, `invoice-${o.orderNumber}.pdf`)}>Invoice</button>
                              <button type="button" className="btn btn-ghost" style={{ padding: '0.25rem 0.5rem', fontSize: '0.75rem' }} onClick={() => downloadPdf(`/admin/orders/${o.orderNumber}/packing-slip`, `packing-${o.orderNumber}.pdf`)}>Packing Slip</button>
                              <button type="button" className="btn btn-ghost" style={{ padding: '0.25rem 0.5rem', fontSize: '0.75rem' }} onClick={() => downloadPdf(`/admin/orders/${o.orderNumber}/shipping-label`, `label-${o.orderNumber}.pdf`)}>Label</button>
                            </div>
                          )}
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          )}

          {tab === 'delivered' && TAB_ACCESS.delivered.includes(role) && (
            <div className={`card ${styles.tableWrap}`}>
              <h2 style={{ marginTop: 0 }}>Delivered Products ({deliveredOrders.length} Orders)</h2>
              <table className={styles.table}>
                <thead><tr><th>Order #</th><th>Delivered Date</th><th>Products</th><th>Status</th><th>Total</th></tr></thead>
                <tbody>
                  {deliveredOrders.map((o) => (
                    <tr key={o.id}>
                      <td><strong>{o.orderNumber}</strong></td>
                      <td>{String(o.deliveredAt || o.updatedAt || '').slice(0, 10)}</td>
                      <td>
                        <div style={{ display: 'flex', flexDirection: 'column', gap: '0.35rem' }}>
                          {(o.items || []).map((i) => {
                            const badge = getItemReturnBadge(i);
                            return (
                              <div key={i.id} style={{ fontSize: '0.85rem', display: 'flex', alignItems: 'center', gap: '0.45rem', flexWrap: 'wrap' }}>
                                <span>• {i.quantity}x {i.productName} ({i.colour}, {i.size})</span>
                                <span className="badge" style={{ background: badge.bg, color: badge.color, fontSize: '0.7rem', padding: '0.12rem 0.45rem' }}>
                                  {badge.label}
                                </span>
                              </div>
                            );
                          })}
                        </div>
                      </td>
                      <td>
                        {o.status === 'PARTIALLY_RETURNED' ? (
                          <span className="badge" style={{ background: '#fff7ed', color: '#c2410c' }}>Delivered (Partial Return)</span>
                        ) : o.status === 'REFUNDED' ? (
                          <span className="badge" style={{ background: '#fef3f2', color: 'var(--color-danger)' }}>Refunded</span>
                        ) : (o.status === 'RETURNED' || o.status === 'RETURNED_APPROVED') ? (
                          <span className="badge" style={{ background: 'var(--color-success)', color: '#fff' }}>Returned</span>
                        ) : (
                          <span className="badge">{o.status.replaceAll('_', ' ')}</span>
                        )}
                      </td>
                      <td>
                        <div>₹{Number(o.totalAmount).toLocaleString('en-IN')}</div>
                        {Number(o.totalRefundedAmount ?? o.refundedAmount ?? 0) > 0 && (
                          <div style={{ fontSize: '0.75rem', color: 'var(--color-danger)' }}>
                            Refunded: ₹{Number(o.totalRefundedAmount ?? o.refundedAmount).toLocaleString('en-IN')}
                          </div>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          {tab === 'returns' && TAB_ACCESS.returns.includes(role) && (
            <div className={`card ${styles.tableWrap}`}>
              <h2>Return &amp; Exchange Requests ({returnsList.length})</h2>
              <table className={styles.table}>
                <thead><tr><th>Return ID</th><th>Order # / ID</th><th>Returned Product</th><th>Type</th><th>Reason</th><th>Customer Photos</th><th>Item Refund</th><th>Status</th><th>Actions</th></tr></thead>
                <tbody>
                  {returnsList.map((r) => {
                    let photos = [];
                    try { photos = r.photoUrlsJson ? JSON.parse(r.photoUrlsJson) : []; } catch { photos = []; }
                    const retQty = r.returnQuantity || r.quantity || 1;
                    return (
                      <tr key={r.id}>
                        <td>#{r.id}</td>
                        <td>
                          <strong>{r.orderNumber || 'N/A'}</strong>
                          <div style={{ fontSize: '0.78rem', color: 'var(--color-text-muted)' }}>Order ID: #{r.orderId || '—'}</div>
                        </td>
                        <td>
                          <div style={{ fontWeight: 600, fontSize: '0.88rem' }}>{r.productName || '—'}</div>
                          <div style={{ fontSize: '0.76rem', color: 'var(--color-text-muted)' }}>
                            {r.sku ? `SKU: ${r.sku} · ` : ''}{r.colour || ''}{r.size ? ` · ${r.size}` : ''} · Qty: {retQty}
                          </div>
                        </td>
                        <td>{r.requestType}</td>
                        <td>{r.reason}</td>
                        <td>
                          {photos.length > 0 ? (
                            <div className={styles.thumbGrid}>
                              {photos.map((url, idx) => (
                                <button
                                  key={idx}
                                  type="button"
                                  onClick={() => setLightboxImageUrl(resolveMediaUrl(url))}
                                  title="Click to view full size"
                                  style={{ padding: 0, border: 'none', background: 'transparent', cursor: 'zoom-in' }}
                                >
                                  <img
                                    src={resolveMediaUrl(url)}
                                    alt={`Return proof ${idx + 1}`}
                                    className={styles.thumb}
                                    onError={(e) => { e.currentTarget.onerror = null; e.currentTarget.src = defaultSareeImg; }}
                                  />
                                </button>
                              ))}
                            </div>
                          ) : '—'}
                        </td>
                        <td>
                          <div><strong>₹{Number(r.refundAmount || 0).toLocaleString('en-IN')}</strong></div>
                          {Number(r.couponDeduction || 0) > 0 && (
                            <div style={{ fontSize: '0.72rem', color: 'var(--color-text-muted)' }}>
                              Gross ₹{Number(r.grossAmount || 0).toLocaleString('en-IN')} − Coupon{r.couponCode ? ` (${r.couponCode})` : ''} ₹{Number(r.couponDeduction).toLocaleString('en-IN')}
                            </div>
                          )}
                        </td>
                        <td className={styles.returnStatusCell}>
                          <span className={`badge ${styles.returnStatusPill}`}>{formatReturnStatusLabel(r.status)}</span>
                          {r.refundMethod && (
                            <div style={{ fontSize: '0.75rem', color: 'var(--color-text-muted)', marginTop: '0.3rem' }}>
                              Preferred: {r.refundMethod === 'STORE_CREDIT' ? 'Store Credit' : 'Bank / Source'}
                              {r.paymentMethod === 'COD' ? ' (COD)' : ''}
                            </div>
                          )}
                        </td>
                        <td>
                          <div className={styles.actionsCell}>
                            {(r.status === 'PENDING' || r.status === 'REQUESTED') && (
                              <>
                                <button type="button" className="btn btn-ghost" style={{ padding: '0.25rem 0.5rem', fontSize: '0.75rem' }} onClick={() => processReturn(r.id, 'APPROVED')}>
                                  Approve
                                </button>
                                <button type="button" className="btn btn-ghost" style={{ padding: '0.25rem 0.5rem', fontSize: '0.75rem', color: 'var(--color-danger)' }} onClick={() => processReturn(r.id, 'REJECTED')}>
                                  Reject
                                </button>
                              </>
                            )}
                            {r.status === 'APPROVED' && (
                              <>
                                {r.paymentMethod !== 'COD' && (
                                  <button type="button" className="btn btn-ghost" style={{ padding: '0.25rem 0.5rem', fontSize: '0.75rem' }} onClick={() => processReturn(r.id, 'APPROVED_REFUNDED_TO_SOURCE', 'ORIGINAL_SOURCE')}>
                                    Refund to Source
                                  </button>
                                )}
                                <button type="button" className="btn btn-ghost" style={{ padding: '0.25rem 0.5rem', fontSize: '0.75rem' }} onClick={() => processReturn(r.id, 'APPROVED_REFUNDED_TO_STORE_CREDIT', 'STORE_CREDIT')}>
                                  Refund to Store Credit
                                </button>
                              </>
                            )}
                            {(r.status === 'APPROVED_REFUNDED_TO_SOURCE' || r.status === 'APPROVED_REFUNDED_TO_STORE_CREDIT' || r.status === 'REFUNDED' || r.status === 'REJECTED') && (
                              <span style={{ fontSize: '0.78rem', color: 'var(--color-text-muted)' }}>Completed</span>
                            )}
                          </div>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          )}

          {tab === 'customers' && TAB_ACCESS.customers.includes(role) && (
            <div className={`card ${styles.tableWrap}`}>
              <h2>Customers ({customers.length})</h2>
              <table className={styles.table}>
                <thead><tr><th>Name</th><th>Email / Phone</th><th>Orders</th><th title="Includes only delivered orders, net of returned and refunded items">Lifetime Value (Net Delivered)</th><th>Status</th><th>Action</th></tr></thead>
                <tbody>
                  {customers.map((c) => (
                    <tr key={c.id}>
                      <td>{c.name}</td>
                      <td>{c.email || c.phone}</td>
                      <td>{c.orderCount}</td>
                      <td>₹{Number(c.lifetimeValue || 0).toLocaleString('en-IN')}</td>
                      <td><span className="badge">{c.status}</span></td>
                      <td>
                        {role === 'OWNER' && c.role === 'CUSTOMER' && (
                          <button type="button" className="btn btn-ghost" style={{ padding: '0.25rem 0.5rem', fontSize: '0.75rem' }} onClick={() => toggleCustomerStatus(c)}>
                            {c.status === 'BLOCKED' ? 'Unblock' : 'Block'}
                          </button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          {tab === 'coupons' && TAB_ACCESS.coupons.includes(role) && (
            <div className={styles.splitGrid}>
              <form onSubmit={saveCoupon} className="card" style={{ padding: '1.25rem' }}>
                <h2>{editingCouponId ? 'Edit Coupon' : 'Create Coupon'}</h2>
                <div className="form-group"><label>Code</label><input className="input" value={newCoupon.code} onChange={(e) => setNewCoupon({ ...newCoupon, code: e.target.value.toUpperCase() })} required /></div>
                <div className="form-group">
                  <label>Type</label>
                  <select className="select" value={newCoupon.discountType} onChange={(e) => setNewCoupon({ ...newCoupon, discountType: e.target.value })}>
                    <option value="PERCENTAGE">Percentage</option>
                    <option value="FLAT">Flat Amount</option>
                    <option value="FREE_SHIPPING">Free Shipping</option>
                    <option value="BUY_X_GET_Y">Buy X Get Y</option>
                  </select>
                </div>
                <div className="form-group"><label>Discount Value</label><input type="number" className="input" value={newCoupon.discountValue} onChange={(e) => setNewCoupon({ ...newCoupon, discountValue: Number(e.target.value) })} /></div>
                <div className="form-group"><label>Minimum Sales / Order Amount (₹)</label><input type="number" className="input" value={newCoupon.minOrderValue} onChange={(e) => setNewCoupon({ ...newCoupon, minOrderValue: Number(e.target.value) })} /></div>
                <div className="form-group"><label>Max Number of Times Coupon Can Be Used</label><input type="number" className="input" value={newCoupon.usageLimit} onChange={(e) => setNewCoupon({ ...newCoupon, usageLimit: Number(e.target.value) })} /></div>
                <div className="form-group" style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                  <input
                    id="coupon-display-toggle"
                    type="checkbox"
                    checked={Boolean(newCoupon.displayOnStorefront)}
                    onChange={(e) => setNewCoupon({ ...newCoupon, displayOnStorefront: e.target.checked })}
                  />
                  <label htmlFor="coupon-display-toggle" style={{ margin: 0, cursor: 'pointer' }}>
                    Display Coupons on Storefront Showcase
                  </label>
                </div>
                <div style={{ display: 'flex', gap: '0.5rem' }}>
                  <button type="submit" className="btn btn-primary">{editingCouponId ? 'Update Coupon' : 'Save Coupon'}</button>
                  {editingCouponId && <button type="button" className="btn btn-ghost" onClick={() => setEditingCouponId(null)}>Cancel</button>}
                </div>
              </form>

              <div className="card" style={{ padding: '1.25rem' }}>
                <h2>Active Coupons ({coupons.length})</h2>
                {coupons.map((c) => (
                  <div key={c.id} style={{ padding: '0.55rem 0', borderBottom: '1px solid var(--color-border)', display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: '0.5rem' }}>
                    <div style={{ fontSize: '0.88rem' }}>
                      <strong>{c.code}</strong> · {c.discountType} ({c.discountValue})<br />
                      <small style={{ color: 'var(--color-text-muted)' }}>
                        Min Order: ₹{c.minOrderValue} · Used: {c.usedCount}{c.usageLimit ? ` / ${c.usageLimit}` : ''}
                      </small>
                    </div>
                    <div className={styles.actionsCell}>
                      <button
                        type="button"
                        className={`btn ${c.displayOnStorefront ? 'btn-primary' : 'btn-outline'}`}
                        style={{ padding: '0.2rem 0.55rem', fontSize: '0.75rem' }}
                        onClick={() => toggleCouponDisplay(c)}
                      >
                        {c.displayOnStorefront ? 'Displayed ✓' : 'Display Coupons'}
                      </button>
                      <button type="button" className="btn btn-ghost" style={{ padding: '0.2rem 0.5rem', fontSize: '0.75rem' }} onClick={() => { setEditingCouponId(c.id); setNewCoupon({ ...c, usageLimit: c.usageLimit || 100 }); }}>Edit</button>
                      <button type="button" className="btn btn-ghost" style={{ padding: '0.2rem 0.5rem', fontSize: '0.75rem', color: 'var(--color-danger)' }} onClick={() => deleteCoupon(c.id, c.code)}>Delete</button>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {tab === 'cms' && TAB_ACCESS.cms.includes(role) && (() => {
            const baseCmsItems = cmsItems.filter((item) => item.placement !== 'COUPONS');
            const visibleCmsItems = cmsFilterPlacement
              ? baseCmsItems.filter((item) => item.placement === cmsFilterPlacement)
              : baseCmsItems;
            return (
            <div>
            <div className={styles.splitGrid}>
              <form onSubmit={saveCmsItem} className="card" style={{ padding: '1.25rem' }}>
                <h2>{editingCmsId ? 'Edit CMS Item' : 'Add Banner / Page / Post'}</h2>
                <div className="form-group">
                  <label>{newCms.placement === 'HERO_SLIDER' && newCms.imageOnly ? 'Slide Label (Optional, hidden on storefront)' : 'Title'}</label>
                  <input
                    className="input"
                    placeholder={newCms.placement === 'HERO_SLIDER' && newCms.imageOnly ? 'e.g. Festive Artwork Banner' : ''}
                    value={newCms.title}
                    onChange={(e) => setNewCms({ ...newCms, title: e.target.value })}
                    required={!(newCms.placement === 'HERO_SLIDER' && newCms.imageOnly)}
                  />
                </div>
                {(newCms.placement === 'STATIC_PAGE' || newCms.placement === 'BLOG') && (
                  <div className="form-group">
                    <label>Slug (URL path, optional)</label>
                    <input
                      className="input"
                      placeholder="e.g. about, return-policy, blog-silk-care"
                      value={newCms.slug || ''}
                      onChange={(e) => setNewCms({ ...newCms, slug: e.target.value })}
                    />
                  </div>
                )}
                <div className="form-group">
                  <label>Placement / Section</label>
                  <select
                    className={`select ${styles.cmsPlacementSelect}`}
                    value={newCms.placement}
                    onChange={(e) => {
                      const nextPlacement = e.target.value;
                      setNewCms({
                        ...newCms,
                        placement: nextPlacement,
                        imageOnly: nextPlacement === 'HERO_SLIDER' ? newCms.imageOnly : false
                      });
                    }}
                  >
                    <option value="ANNOUNCEMENT">Announcement Bar</option>
                    <option value="HERO_SLIDER">Hero Slider</option>
                    <option value="STATIC_PAGE">Static Page</option>
                    <option value="BLOG">Blog / Journal Post</option>
                  </select>
                </div>
                {newCms.placement === 'HERO_SLIDER' && (
                  <div className="form-group">
                    <label style={{ display: 'inline-flex', alignItems: 'center', gap: '0.5rem', cursor: 'pointer', fontWeight: 600 }}>
                      <input
                        type="checkbox"
                        checked={Boolean(newCms.imageOnly)}
                        onChange={(e) => setNewCms({ ...newCms, imageOnly: e.target.checked })}
                      />
                      Image Only (No Text / No Buttons)
                    </label>
                  </div>
                )}
                {newCms.placement === 'HERO_SLIDER' && !newCms.imageOnly && (
                  <div className="form-group">
                    <label>Badge / Pill Text (Optional)</label>
                    <input
                      className="input"
                      placeholder="e.g. FESTIVE & BRIDAL 2026"
                      value={newCms.badgeText || ''}
                      onChange={(e) => setNewCms({ ...newCms, badgeText: e.target.value })}
                    />
                  </div>
                )}
                {newCms.placement === 'HERO_SLIDER' && (
                  <>
                  <div className="form-group">
                    <label>Hero Slider Image (Required)</label>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', flexWrap: 'wrap' }}>
                      <label className="btn btn-outline" style={{ cursor: 'pointer', margin: 0 }}>
                        {cmsUploading ? 'Uploading...' : 'Upload Image'}
                        <input
                          type="file"
                          accept="image/*"
                          onChange={handleCmsImageUpload}
                          disabled={cmsUploading}
                          style={{ display: 'none' }}
                        />
                      </label>
                      {newCms.imageUrl && (
                        <button
                          type="button"
                          className="btn btn-ghost"
                          style={{ fontSize: '0.78rem', color: 'var(--color-danger)' }}
                          onClick={() => setNewCms((prev) => ({ ...prev, imageUrl: '' }))}
                        >
                          Remove Image
                        </button>
                      )}
                    </div>
                    <div style={{ fontSize: '0.76rem', color: 'var(--color-text-muted)', marginTop: '0.35rem' }}>
                      Recommended: 16:6 widescreen (e.g., 1440 &times; 460 px). Fits fixed Hero Slider frame edge-to-edge.
                    </div>
                  </div>
                  {!newCms.imageOnly && (
                  <>
                  <div className="form-group">
                    <label>Theme Color</label>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', flexWrap: 'wrap' }}>
                      {HERO_THEME_PRESETS.map((preset) => {
                        const active = (newCms.themeColor || '#5e1322').toLowerCase() === preset.value.toLowerCase();
                        return (
                          <button
                            key={preset.value}
                            type="button"
                            title={preset.label}
                            aria-label={`Select theme color ${preset.label}`}
                            onClick={() => setNewCms((prev) => ({ ...prev, themeColor: preset.value }))}
                            style={{
                              width: '28px',
                              height: '28px',
                              borderRadius: '50%',
                              background: preset.value,
                              border: active ? '2px solid #1a1110' : '2px solid #fff',
                              boxShadow: active ? '0 0 0 2px #b8860b' : '0 0 0 1px var(--color-border)',
                              cursor: 'pointer'
                            }}
                          />
                        );
                      })}
                      <label style={{ display: 'inline-flex', alignItems: 'center', gap: '0.35rem', fontSize: '0.8rem', marginLeft: '0.25rem' }}>
                        <span>Custom</span>
                        <input
                          type="color"
                          value={/^#[0-9a-fA-F]{6}$/.test(newCms.themeColor || '') ? newCms.themeColor : '#5e1322'}
                          onChange={(e) => setNewCms((prev) => ({ ...prev, themeColor: e.target.value }))}
                          aria-label="Custom hero theme color"
                          style={{ width: '34px', height: '28px', padding: 0, border: '1px solid var(--color-border)', borderRadius: '4px', cursor: 'pointer', background: 'transparent' }}
                        />
                      </label>
                      <span style={{ fontSize: '0.78rem', color: 'var(--color-muted)', fontFamily: 'monospace' }}>
                        {newCms.themeColor || '#5e1322'}
                      </span>
                    </div>
                  </div>
                  <div className="form-group">
                    <label>CTA Link (Optional)</label>
                    <input
                      className="input"
                      placeholder="/shop?collection=wedding"
                      value={newCms.linkUrl || ''}
                      onChange={(e) => setNewCms({ ...newCms, linkUrl: e.target.value })}
                    />
                  </div>
                  </>
                  )}
                  </>
                )}
                {newCms.placement === 'BLOG' && (
                  <div className="form-group">
                    <label>Journal Image (Optional)</label>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', flexWrap: 'wrap' }}>
                      <label className="btn btn-outline" style={{ cursor: 'pointer', margin: 0 }}>
                        {cmsUploading ? 'Uploading...' : 'Upload Image'}
                        <input
                          type="file"
                          accept="image/*"
                          onChange={handleCmsImageUpload}
                          disabled={cmsUploading}
                          style={{ display: 'none' }}
                        />
                      </label>
                      {newCms.imageUrl && (
                        <button
                          type="button"
                          className="btn btn-ghost"
                          style={{ fontSize: '0.78rem', color: 'var(--color-danger)' }}
                          onClick={() => setNewCms((prev) => ({ ...prev, imageUrl: '' }))}
                        >
                          Remove Image
                        </button>
                      )}
                    </div>
                    {newCms.imageUrl && (
                      <div style={{ marginTop: '0.6rem', maxWidth: '280px' }}>
                        <img
                          src={resolveMediaUrl(newCms.imageUrl, defaultSareeImg)}
                          alt={newCms.title || 'Journal post preview'}
                          onError={(e) => { e.currentTarget.onerror = null; e.currentTarget.src = defaultSareeImg; }}
                          style={{ width: '100%', height: '160px', objectFit: 'cover', objectPosition: 'center', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', display: 'block' }}
                        />
                      </div>
                    )}
                    <div style={{ fontSize: '0.76rem', color: 'var(--color-text-muted)', marginTop: '0.35rem' }}>
                      Optional. Fits the fixed Journal frame on the landing page; if omitted, a decorative quote panel is shown.
                    </div>
                  </div>
                )}
                {!(newCms.placement === 'HERO_SLIDER' && newCms.imageOnly) && (
                  <div className="form-group"><label>Content</label><textarea className="textarea" rows={3} value={newCms.content} onChange={(e) => setNewCms({ ...newCms, content: e.target.value })} /></div>
                )}
                <div style={{ display: 'flex', gap: '0.5rem' }}>
                  <button type="submit" className="btn btn-primary" disabled={cmsUploading}>{editingCmsId ? 'Update Content' : 'Save Content'}</button>
                  {editingCmsId && <button type="button" className="btn btn-ghost" onClick={() => { setEditingCmsId(null); setNewCms({ title: '', slug: '', placement: 'HERO_SLIDER', content: '', imageUrl: '', linkUrl: '', themeColor: '#5e1322', badgeText: '', imageOnly: false, status: 'PUBLISHED' }); }}>Cancel</button>}
                </div>
              </form>
              <div className="card" style={{ padding: '1.25rem', display: 'flex', flexDirection: 'column', minHeight: 0 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: '0.5rem', flexWrap: 'wrap', marginBottom: '0.75rem' }}>
                  <h2 style={{ margin: 0 }}>Published CMS Items ({visibleCmsItems.length})</h2>
                  <select
                    className={`select ${styles.cmsPlacementSelect}`}
                    value={cmsFilterPlacement}
                    onChange={(e) => setCmsFilterPlacement(e.target.value)}
                    aria-label="Filter CMS items by section"
                  >
                    <option value="">All Sections ({baseCmsItems.length})</option>
                    <option value="ANNOUNCEMENT">Announcement Bar</option>
                    <option value="HERO_SLIDER">Hero Slider</option>
                    <option value="STATIC_PAGE">Static Page</option>
                    <option value="BLOG">Blog / Journal Post</option>
                  </select>
                </div>
                <div className={styles.cmsItemsScroll}>
                {visibleCmsItems.map((item) => (
                  <div key={item.id} style={{ padding: '0.6rem 0', borderBottom: '1px solid var(--color-border)', fontSize: '0.88rem', display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: '0.75rem', flexWrap: 'wrap' }}>
                    <div style={{ flex: '1 1 220px', minWidth: 0 }}>
                      <div style={{ display: 'flex', alignItems: 'center', gap: '0.45rem' }}>
                        {item.placement === 'HERO_SLIDER' && (
                          <span
                            title={`Theme: ${item.themeColor || '#5e1322'}`}
                            style={{ width: '12px', height: '12px', borderRadius: '50%', background: item.themeColor || '#5e1322', display: 'inline-block', border: '1px solid rgba(0,0,0,0.2)', flexShrink: 0 }}
                          />
                        )}
                        <strong>{item.title}</strong>
                        {item.placement === 'HERO_SLIDER' && item.imageOnly && (
                          <span className="badge" style={{ fontSize: '0.68rem', padding: '0.1rem 0.45rem' }}>Image Only</span>
                        )}
                      </div>
                      <div style={{ marginTop: '0.3rem', display: 'flex', alignItems: 'center', gap: '0.6rem', flexWrap: 'wrap' }}>
                        <select className={`select ${styles.cmsPlacementSelect}`} value={item.placement} onChange={(e) => reassignCmsPlacement(item, e.target.value)} aria-label={`Reassign ${item.title}`}>
                          <option value="ANNOUNCEMENT">Announcement Bar</option>
                          <option value="HERO_SLIDER">Hero Slider</option>
                          <option value="STATIC_PAGE">Static Page</option>
                          <option value="BLOG">Blog / Journal Post</option>
                        </select>
                        {item.placement === 'STATIC_PAGE' && item.slug && (
                          <Link
                            to={`/page/${item.slug}`}
                            style={{ fontSize: '0.78rem', color: 'var(--color-primary)', textDecoration: 'underline', whiteSpace: 'nowrap' }}
                          >
                            View Page (/page/{item.slug})
                          </Link>
                        )}
                      </div>
                    </div>
                    <div className={styles.actionsCell}>
                      <button type="button" className="btn btn-ghost" style={{ padding: '0.2rem 0.5rem', fontSize: '0.75rem' }} onClick={() => { setEditingCmsId(item.id); setNewCms({ ...item, badgeText: item.badgeText || '', themeColor: item.themeColor || '#5e1322', imageOnly: Boolean(item.imageOnly) }); }}>Edit</button>
                      <button type="button" className="btn btn-ghost" style={{ padding: '0.2rem 0.5rem', fontSize: '0.75rem', color: 'var(--color-danger)' }} onClick={() => deleteCmsItem(item.id, item.title)}>Delete</button>
                    </div>
                  </div>
                ))}
                </div>
              </div>
            </div>
            {newCms.placement === 'HERO_SLIDER' && Boolean(newCms.imageUrl?.trim()) && (
              <div className="card" style={{ padding: '1.25rem', marginTop: '1rem' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem', flexWrap: 'wrap', gap: '0.5rem' }}>
                  <h2 style={{ margin: 0 }}>Full Hero Slide Preview</h2>
                  <span style={{ fontSize: '0.82rem', color: 'var(--color-muted)' }}>Live storefront dimensions &amp; theme</span>
                </div>
                <HeroBanner previewSlide={newCms} />
              </div>
            )}
            </div>
            );
          })()}

          {tab === 'support' && TAB_ACCESS.support.includes(role) && (
            <div className={`card ${styles.tableWrap}`}>
              <h2 style={{ marginTop: 0 }}>Customer Support Tickets ({supportTickets.length})</h2>
              <table className={styles.table}>
                <thead><tr><th>Ticket #</th><th>Customer</th><th>Subject &amp; Message</th><th>Status</th><th>Reply &amp; Update</th></tr></thead>
                <tbody>
                  {supportTickets.map((t) => (
                    <tr key={t.id}>
                      <td><strong>{t.ticketNumber}</strong>{t.orderNumber ? <div><small>Order: {t.orderNumber}</small></div> : null}</td>
                      <td>{t.name}<div style={{ fontSize: '0.78rem', color: 'var(--color-text-muted)' }}>{t.email}</div></td>
                      <td><strong>{t.subject}</strong><div style={{ fontSize: '0.82rem' }}>{t.message}</div></td>
                      <td><span className="badge">{t.status}</span></td>
                      <td>
                        <input
                          className="input"
                          style={{ fontSize: '0.82rem', marginBottom: '0.35rem' }}
                          placeholder="Reply to customer..."
                          value={ticketReplies[t.id] ?? t.adminReply ?? ''}
                          onChange={(e) => setTicketReplies({ ...ticketReplies, [t.id]: e.target.value })}
                        />
                        <div className={styles.actionsCell}>
                          <button type="button" className="btn btn-ghost" style={{ padding: '0.2rem 0.5rem', fontSize: '0.75rem' }} onClick={() => updateSupportTicket(t.id, 'IN_PROGRESS')}>In Progress</button>
                          <button type="button" className="btn btn-outline" style={{ padding: '0.2rem 0.5rem', fontSize: '0.75rem' }} onClick={() => updateSupportTicket(t.id, 'RESOLVED')}>Resolve</button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          {tab === 'reports' && TAB_ACCESS.reports.includes(role) && (
            <div className="card" style={{ padding: '1.25rem' }}>
              <h2>Business Reports &amp; Exports</h2>
              <form onSubmit={loadReport} style={{ display: 'flex', flexWrap: 'wrap', gap: '0.75rem', alignItems: 'flex-end', marginBottom: '1rem' }}>
                <div>
                  <label style={{ display: 'block', fontSize: '0.82rem', fontWeight: 600 }}>Report Type</label>
                  <select className="select" value={reportType} onChange={(e) => setReportType(e.target.value)}>
                    <option value="sales">Sales Report</option>
                    <option value="products">Product Performance</option>
                    <option value="inventory">Inventory Report</option>
                    <option value="customers">Customer Report</option>
                    <option value="coupons">Coupon Report</option>
                    <option value="returns">Returns Report</option>
                  </select>
                </div>
                <div>
                  <label style={{ display: 'block', fontSize: '0.82rem', fontWeight: 600 }}>From *</label>
                  <input type="date" className="input" value={reportFrom} onChange={(e) => setReportFrom(e.target.value)} required />
                </div>
                <div>
                  <label style={{ display: 'block', fontSize: '0.82rem', fontWeight: 600 }}>To *</label>
                  <input type="date" className="input" value={reportTo} onChange={(e) => setReportTo(e.target.value)} required />
                </div>
                <button type="submit" className="btn btn-primary">Generate</button>
                <button type="button" className="btn btn-outline" onClick={handleExportSalesCsv}>
                  Export Sales CSV
                </button>
              </form>
              {reportData && (
                <div style={{ marginTop: '1rem' }}>
                  {reportData.type === 'sales' && (
                    <>
                      <div className={styles.metricsGrid} style={{ marginBottom: '1rem' }}>
                        <div className="card" style={{ padding: '1rem' }}><div className={styles.metricLabel}>Orders</div><div className={styles.metricValue}>{reportData.orderCount}</div></div>
                        <div className="card" style={{ padding: '1rem' }}><div className={styles.metricLabel}>Gross Revenue</div><div className={styles.metricValue}>₹{Number(reportData.grossRevenue || 0).toLocaleString('en-IN')}</div></div>
                        <div className="card" style={{ padding: '1rem' }}><div className={styles.metricLabel}>Refunded Amount</div><div className={styles.metricValue}>₹{Number(reportData.refundedAmount || 0).toLocaleString('en-IN')}</div></div>
                        <div className="card" style={{ padding: '1rem' }}><div className={styles.metricLabel}>Total Sales Amount</div><div className={styles.metricValue}>₹{Number(reportData.totalSalesAmount ?? reportData.grossRevenue ?? 0).toLocaleString('en-IN')}</div></div>
                        <div className="card" style={{ padding: '1rem' }}><div className={styles.metricLabel}>Total GST Collected (5%)</div><div className={styles.metricValue}>₹{Number(reportData.totalGst || 0).toLocaleString('en-IN')}</div></div>
                      </div>
                      <div style={{ overflowX: 'auto' }}>
                        <table className={styles.table}>
                          <thead><tr><th>Order #</th><th>Date</th><th>Status</th><th>Payment</th><th>GST</th><th>Total</th></tr></thead>
                          <tbody>
                            {(reportData.rows || []).map((o) => (
                              <tr key={o.id}>
                                <td>{o.orderNumber}</td><td>{String(o.createdAt || '').slice(0, 10)}</td>
                                <td><span className="badge">{o.status}</span></td><td>{o.paymentMethod} ({o.paymentStatus})</td>
                                <td>₹{Number(o.gstAmount || 0).toLocaleString('en-IN')}</td><td>₹{Number(o.totalAmount || 0).toLocaleString('en-IN')}</td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      </div>
                    </>
                  )}
                  {reportData.type === 'inventory' && (
                    <div style={{ overflowX: 'auto' }}>
                      <table className={styles.table}>
                        <thead><tr><th>SKU</th><th>Colour</th><th>Size</th><th>Price</th><th>Stock</th><th>Reserved</th><th>Available</th></tr></thead>
                        <tbody>
                          {(reportData.variants || []).map((v) => (
                            <tr key={v.id}><td><strong>{v.sku}</strong></td><td>{v.colour}</td><td>{v.size}</td><td>₹{Number(v.price || 0).toLocaleString('en-IN')}</td><td>{v.stock}</td><td>{v.reservedStock}</td><td>{v.availableStock}</td></tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                  {reportData.type === 'products' && (
                    <div style={{ overflowX: 'auto' }}>
                      <table className={styles.table}>
                        <thead><tr><th>Product</th><th>Type</th><th>Fabric</th><th>Price</th><th>MRP</th><th>Status</th></tr></thead>
                        <tbody>
                          {(reportData.products || []).map((p) => (
                            <tr key={p.id}><td><strong>{p.name}</strong></td><td>{p.productType}</td><td>{p.fabric}</td><td>₹{Number(p.basePrice || 0).toLocaleString('en-IN')}</td><td>₹{Number(p.mrp || 0).toLocaleString('en-IN')}</td><td><span className="badge">{p.status}</span></td></tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                  {reportData.type === 'customers' && (
                    <div style={{ overflowX: 'auto' }}>
                      <p style={{ fontWeight: 600 }}>Total Registered Accounts: {reportData.totalUsers}</p>
                      <table className={styles.table}>
                        <thead><tr><th>Name</th><th>Email</th><th>Phone</th><th>Role</th><th>Status</th></tr></thead>
                        <tbody>
                          {(reportData.users || []).map((u) => (
                            <tr key={u.id}><td>{u.name}</td><td>{u.email || '—'}</td><td>{u.phone || '—'}</td><td>{u.role}</td><td><span className="badge">{u.status}</span></td></tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                  {reportData.type === 'coupons' && (
                    <div style={{ overflowX: 'auto' }}>
                      <table className={styles.table}>
                        <thead><tr><th>Code</th><th>Type</th><th>Value</th><th>Min Order</th><th>Used</th></tr></thead>
                        <tbody>
                          {(reportData.coupons || []).map((c) => (
                            <tr key={c.id}><td><strong>{c.code}</strong></td><td>{c.discountType}</td><td>{c.discountValue}</td><td>₹{Number(c.minOrderValue || 0).toLocaleString('en-IN')}</td><td>{c.usedCount}{c.usageLimit ? ` / ${c.usageLimit}` : ''}</td></tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                  {reportData.type === 'returns' && (
                    <div style={{ overflowX: 'auto' }}>
                      <table className={styles.table}>
                        <thead><tr><th>ID</th><th>Type</th><th>Reason</th><th>Refund Amount</th><th>Method</th><th>Status</th></tr></thead>
                        <tbody>
                          {(reportData.returns || []).map((r) => (
                            <tr key={r.id}><td>#{r.id}</td><td>{r.requestType}</td><td>{r.reason}</td><td>₹{Number(r.refundAmount || 0).toLocaleString('en-IN')}</td><td>{r.refundMethod}</td><td><span className="badge">{r.status}</span></td></tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                </div>
              )}
            </div>
          )}

          {tab === 'staff-users' && TAB_ACCESS['staff-users'].includes(role) && (
            <div className={`card ${styles.tableWrap}`}>
              <h2 style={{ marginTop: 0 }}>Staff User Management</h2>
              <form onSubmit={saveStaffUser} style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(170px, 1fr))', gap: '0.75rem', marginBottom: '1.25rem', alignItems: 'end' }}>
                <div>
                  <label style={{ display: 'block', fontSize: '0.8rem', fontWeight: 600 }}>Full Name</label>
                  <input className="input" value={staffForm.name} onChange={(e) => setStaffForm({ ...staffForm, name: e.target.value })} required />
                </div>
                <div>
                  <label style={{ display: 'block', fontSize: '0.8rem', fontWeight: 600 }}>Email / Username</label>
                  <input type="email" className="input" value={staffForm.email} onChange={(e) => setStaffForm({ ...staffForm, email: e.target.value })} required />
                </div>
                <div>
                  <label style={{ display: 'block', fontSize: '0.8rem', fontWeight: 600 }}>Mobile (10 digits)</label>
                  <input className="input" maxLength={10} value={staffForm.phone} onChange={(e) => setStaffForm({ ...staffForm, phone: e.target.value.replace(/\D/g, '').slice(0, 10) })} placeholder="Optional" />
                </div>
                <div>
                  <label style={{ display: 'block', fontSize: '0.8rem', fontWeight: 600 }}>Role</label>
                  <select className="select" value={staffForm.role} onChange={(e) => setStaffForm({ ...staffForm, role: e.target.value })}>
                    <option value="CATALOGUE_MANAGER">Catalogue Manager</option>
                    <option value="ORDER_STAFF">Order / Support Staff</option>
                    <option value="MARKETING_MANAGER">Marketing Manager</option>
                  </select>
                </div>
                <div>
                  <label style={{ display: 'block', fontSize: '0.8rem', fontWeight: 600 }}>Status</label>
                  <select className="select" value={staffForm.status} onChange={(e) => setStaffForm({ ...staffForm, status: e.target.value })}>
                    <option value="ACTIVE">Active</option>
                    <option value="BLOCKED">Blocked</option>
                  </select>
                </div>
                <div>
                  <label style={{ display: 'block', fontSize: '0.8rem', fontWeight: 600 }}>
                    {editingStaffId ? 'New Password (optional)' : 'Password'}
                  </label>
                  <input
                    type="password"
                    className="input"
                    minLength={editingStaffId ? undefined : 6}
                    required={!editingStaffId}
                    value={staffForm.password}
                    onChange={(e) => setStaffForm({ ...staffForm, password: e.target.value })}
                    placeholder={editingStaffId ? 'Leave blank to keep' : 'Min 6 chars'}
                  />
                </div>
                <div style={{ display: 'flex', gap: '0.5rem' }}>
                  <button type="submit" className="btn btn-primary">{editingStaffId ? 'Update User' : 'Add Staff User'}</button>
                  {editingStaffId && (
                    <button type="button" className="btn btn-ghost" onClick={resetStaffForm}>Cancel</button>
                  )}
                </div>
              </form>

              <table className={styles.table}>
                <thead>
                  <tr>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Phone</th>
                    <th>Role</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {staffUsers.map((s) => (
                    <tr key={s.id}>
                      <td><strong>{s.name}</strong></td>
                      <td>{s.email}</td>
                      <td>{s.phone || '—'}</td>
                      <td><span className="badge">{s.role.replaceAll('_', ' ')}</span></td>
                      <td><span className="badge">{s.status}</span></td>
                      <td>
                        <div className={styles.actionsCell}>
                          {s.role === 'OWNER' ? (
                            <span style={{ fontSize: '0.78rem', color: 'var(--color-text-muted)' }}>Single Owner</span>
                          ) : (
                            <>
                              <button type="button" className="btn btn-ghost" style={{ padding: '0.25rem 0.5rem', fontSize: '0.75rem' }} onClick={() => startEditStaff(s)}>
                                Edit
                              </button>
                              <button
                                type="button"
                                className="btn btn-ghost"
                                style={{ padding: '0.25rem 0.5rem', fontSize: '0.75rem', color: 'var(--color-danger)' }}
                                onClick={() => deleteStaffUser(s)}
                              >
                                Delete
                              </button>
                            </>
                          )}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          {tab === 'audit' && TAB_ACCESS.audit.includes(role) && (
            <div className={`card ${styles.tableWrap}`}>
              <h2 style={{ marginTop: 0 }}>Roles &amp; Audit Logs (Who Did What)</h2>
              <table className={styles.table}>
                <thead>
                  <tr>
                    <th>Who (Actor &amp; Role)</th>
                    <th>Action</th>
                    <th>Target</th>
                    <th>Details</th>
                    <th>Timestamp</th>
                  </tr>
                </thead>
                <tbody>
                  {auditLogs.map((log) => (
                    <tr key={log.id}>
                      <td>
                        <strong>{log.actorName || 'System'}</strong>
                        <div style={{ fontSize: '0.78rem', color: 'var(--color-text-muted)' }}>
                          {log.actorEmail} · <span className="badge">{log.actorRole || 'SYSTEM'}</span>
                        </div>
                      </td>
                      <td><strong>{log.action}</strong></td>
                      <td>{log.entityType} #{log.entityId}</td>
                      <td>{log.details}</td>
                      <td style={{ fontSize: '0.82rem', color: 'var(--color-text-muted)' }}>
                        {String(log.createdAt || '').replace('T', ' ').slice(0, 19)}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
          {tab === 'change-password' && TAB_ACCESS['change-password'].includes(role) && (
            <form onSubmit={handleStaffChangePassword} className="card" style={{ padding: '1.5rem', maxWidth: '480px' }}>
              <h2 style={{ marginTop: 0 }}>Change Password</h2>
              <div className="form-group">
                <label>Current Password</label>
                <input
                  type="password"
                  className="input"
                  value={staffPwd.currentPassword}
                  onChange={(e) => setStaffPwd({ ...staffPwd, currentPassword: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>New Password</label>
                <input
                  type="password"
                  className="input"
                  minLength={6}
                  value={staffPwd.newPassword}
                  onChange={(e) => setStaffPwd({ ...staffPwd, newPassword: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Confirm New Password</label>
                <input
                  type="password"
                  className="input"
                  minLength={6}
                  value={staffPwd.confirmPassword}
                  onChange={(e) => setStaffPwd({ ...staffPwd, confirmPassword: e.target.value })}
                  required
                />
              </div>
              <button type="submit" className="btn btn-primary">Update Password</button>
            </form>
          )}
        </div>
      </div>

      {lightboxImageUrl && (
        <div
          role="dialog"
          aria-modal="true"
          aria-label="Full-size return damage photo"
          onClick={() => setLightboxImageUrl(null)}
          style={{
            position: 'fixed', inset: 0, background: 'rgba(18, 15, 13, 0.85)',
            display: 'grid', placeItems: 'center', zIndex: 120, padding: '1.5rem'
          }}
        >
          <div onClick={(e) => e.stopPropagation()} style={{ position: 'relative', maxWidth: '92vw', maxHeight: '90vh' }}>
            <button
              type="button"
              className="btn btn-primary"
              onClick={() => setLightboxImageUrl(null)}
              style={{ position: 'absolute', top: -14, right: -14, borderRadius: '999px', padding: '0.35rem 0.7rem' }}
            >
              ✕ Close
            </button>
            <img
              src={resolveMediaUrl(lightboxImageUrl)}
              alt="Customer return damage full size"
              onError={(e) => { e.currentTarget.onerror = null; e.currentTarget.src = defaultSareeImg; }}
              style={{ maxWidth: '90vw', maxHeight: '85vh', borderRadius: 'var(--radius-md)', objectFit: 'contain', background: '#fff' }}
            />
          </div>
        </div>
      )}
    </main>
  );
}
